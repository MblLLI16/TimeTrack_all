using GrpcDotNetNamedPipes;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Options;
using Microsoft.Win32;
using Serilog;
using TimeTracker.Communication.Grpc;
using TimeTracker.Data;
using TimeTracker.Domain;
using TimeTracker.Domain.EventSource;
using TimeTracker.Forms;
using TimeTracker.Integrations.TimeTrackerBackend;
using TimeTracker.Tools;
using Microsoft.Extensions.Logging;
using Grpc.Net.Client;

namespace TimeTracker
{
    /// <summary>
    /// Класс для настройки отправки событий в дебаг режиме
    /// </summary>
    public class DebugOptions
    {
        // Включение консоли для отладки
        public bool EnableConsole { get; set; }
        // Отправка событий на сервер
        public bool SendEvents { get; set; }
    }

    /// <summary>
    /// Класс для настройки отправки событий
    /// </summary>
    public class SendEventsOptions
    {
        // Включение отправки событий
        public bool SendEvents { get; set; }
        // Токен доступа для сервиса
        public string? AccessToken { get; internal set; }
    }

    /// <summary>
    /// Класс для настройки адреса и эндпоинта сервера
    /// </summary>
    public class TimeTrackerServerOptions
    {
        // Адрес сервера
        public string Address { get; set; }
        // Эндпоинт сервера
        public string Endpoint { get; set; }
    }

    /// <summary>
    /// Класс для настройки таймаутов активности
    /// </summary>
    public class ActivityTimeoutOptions
    {
        // Таймаут отсутствия активности при AFK
        public int AfkTimeOutSeconds { get; set; } = 120;
        // Таймаут пассивного состояния
        public int PassiveTimeOutSeconds { get; set; } = 120;
        // Таймаут активации окна
        public int ActivateWindowTimeoutSeconds { get; set; } = 20;
    }

    public class Program
    {
        public class GrpcOptions
        {
            public string Address { get; set; } = string.Empty;
            public string Endpoint { get; set; } = string.Empty;
        }

        [STAThread]
        static async Task Main()
        {
            ApplicationConfiguration.Initialize();

            var env = Environment.GetEnvironmentVariable("ENVIRONMENT");

            var configuration = new ConfigurationBuilder()
                .SetBasePath(Directory.GetCurrentDirectory())
                .AddJsonFile("appsettings.json", optional: false, reloadOnChange: true)
                .AddJsonFile($"appsettings.{env}.json", optional: true)
                .AddEnvironmentVariables()
                .Build();

            // Настройка логгера
            var logger = new LoggerConfiguration()
                .ReadFrom.Configuration(configuration)
                .CreateLogger();

            Log.Logger = logger;

            var sc = new ServiceCollection();

            // Регистрация зависимостей
            sc.AddSingleton<IConfiguration>(configuration);
            sc.Configure<GrpcOptions>(configuration.GetSection("Grpc"));
            sc.Configure<DebugOptions>(configuration.GetSection("Debug"));

            // Добавляем логирование
            sc.AddLogging(loggingBuilder =>
            {
                loggingBuilder.ClearProviders();
                loggingBuilder.AddSerilog(logger, dispose: true);
                loggingBuilder.AddConfiguration(configuration.GetSection("Logging"));
            });

            // Регистрация логгеров
            sc.AddSingleton(logger);
            sc.AddSingleton<ILoggerFactory>(sp => LoggerFactory.Create(builder =>
            {
                builder.AddSerilog(logger, dispose: true);
                builder.AddConfiguration(configuration.GetSection("Logging"));
            }));
            sc.AddSingleton(typeof(ILogger<>), typeof(Logger<>));

            // Регистрация остальных зависимостей
            sc.AddScoped<Daemon>();
            sc.AddSingleton<IScheduler, Scheduler>();
            sc.AddSingleton<UserStateMachine>();
            sc.AddTransient(typeof(DelayStateChanger<>));
            sc.AddDbContext<AppDBContext>();
            sc.AddSingleton<AccessTokenManager>();
            sc.AddSingleton<SendEventsOptions>(new SendEventsOptions());
            sc.AddTransient<IPCAuthService>();
            sc.AddTransient<AuthForm>();
            sc.AddSingleton<AuthManager>();

            try
            {
                var sp = sc.BuildServiceProvider();
                var programLogger = sp.GetRequiredService<ILogger<Program>>();
                programLogger.LogInformation("Starting application...");

#if (!DEBUG)
                sc.Configure<DebugOptions>(x =>
                {
                    x.SendEvents = false;
                });
#endif

                var authManager = sp.GetRequiredService<AuthManager>();
                var debugOptions = sp.GetRequiredService<IOptions<DebugOptions>>();

                await StartGrpc(sp);

                if (!await authManager.EnsureAuthorized() && !debugOptions.Value.SendEvents)
                {
                    programLogger.LogWarning("Application starting without authorization");
                }
                else if (debugOptions.Value.SendEvents)
                {
                    programLogger.LogInformation("Debug mode: events will be sent without authorization");
                }

                // Запуск приложения
                programLogger.LogInformation("Application started successfully");
                Application.Run(sp.GetRequiredService<Daemon>());
            }
            catch (Exception ex)
            {
                Log.Error(ex, "Application startup failed");
                throw;
            }
            finally
            {
                Log.CloseAndFlush();
            }
        }

        /// <summary>
        /// Добавляет пользовательский протокол URL в реестр Windows.
        /// Это позволяет приложению обрабатывать ссылки вида "tt://...".
        /// </summary>
        private static void AddCustomURLProtocol()
        {
            // Получаем текущую директорию и путь к исполняемому файлу приложения
            var folder = Directory.GetCurrentDirectory();
            var path = Path.Combine(folder, "TimeTracker.exe");

            // Создаём новый ключ в реестре для нашего протокола URL
            RegistryKey key = Registry.CurrentUser.CreateSubKey(@"Software\Classes\tt");
            // Устанавливаем значения для этого ключа
            key.SetValue("", "URL:myprotocol");
            key.SetValue("URL Protocol", "");

            // Создаём подключ, который будет обрабатывать открытие ссылок нашего протокола
            RegistryKey shell = key.CreateSubKey(@"shell\open\command");
            // Устанавливаем команду для запуска приложения с переданными аргументами
            shell.SetValue("", $"{path} %1");
        }

        /// <summary>
        /// Запускает gRPC сервер, который будет обрабатывать аутентификацию через IPC (Inter-Process Communication).
        /// </summary>
        private static async Task StartGrpc(IServiceProvider sp)
        {
            // Если переданы аргументы командной строки, значит это клиентское приложение, которое отправляет запрос на аутентификацию
            var args = Environment.GetCommandLineArgs();
            if (args.Length != 0)
            {
                var grpcOptions = sp.GetService<IOptions<GrpcOptions>>()!;
                var channel = GrpcChannel.ForAddress($"net.pipe://localhost/{grpcOptions.Value.Endpoint}");
                var client = new AuthService.AuthServiceClient(channel);

                try
                {
                    await client.SetAuthAsync(new AuthRequest { Data = string.Join(" ", args) });
                }
                finally
                {
                    await channel.ShutdownAsync();
                }
                return;
            }

            var server = new NamedPipeServer("MY_PIPE_NAME");
            AuthService.BindService(server.ServiceBinder, sp.GetService<IPCAuthService>()!);
            server.Start();
        }
    }
}

using Gma.System.MouseKeyHook;
using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;
using System.Runtime.InteropServices;
using TimeTracker.Domain;
using TimeTracker.Domain.EventSource;
using TimeTracker.Tools;

namespace TimeTracker
{
    public class Daemon : ApplicationContext
    {
        private NotifyIcon trayIcon;

        /// <summary>
        /// События Клавиатуры и мышки
        /// </summary>
        private readonly IKeyboardMouseEvents _globalHooks;

        /// <summary>
        /// События открытия и переключения Окошек
        /// </summary>
        private readonly WindowHooks _windowsHooks;

        /// <summary>
        /// События на аудиодевайсах
        /// </summary>
        private readonly AudioDevicesHooks _audioDevicesHooks;

        private readonly ILogger<Daemon> _logger;

        /// <summary>
        /// Машина состояний отслеживающая переход в АФК
        /// </summary>
        private readonly UserStateMachine _userAfkStateMachine;


        public Daemon(ILogger<Daemon> logger, UserStateMachine afkStateMachine, SaveEventsService saveEventsService, IScheduler scheduler, IOptions<ActivityTimeoutOptions> activityOptions, IOptions<DebugOptions> debugOptions, IOptions<TrackingFeatureOptions> trackingFeatureOptions)
        {
            _audioDevicesHooks = new AudioDevicesHooks(scheduler);

            _windowsHooks = new WindowHooks();

            _logger = logger;
            _userAfkStateMachine = afkStateMachine;

            var delayWindowStateChanger = new DelayStateChanger<(string Process, string Title, string Url)>(scheduler, activityOptions, logger);

            if (debugOptions.Value.EnableConsole)
            {
                AllocConsole();
            }

            _logger.LogInformation("Start");

            BuildTrayMenu();

            try
            {
                _audioDevicesHooks.OnAudioDevicesAction += _userAfkStateMachine.ProcessEvent;

                // Пришел иваеент по статусу активности пользователья
                _userAfkStateMachine.OnChangeState += state =>
                {
                    // Если АФК то сбрасываем текущее активное окно
                    if (state is State.AFK)
                    {
                        delayWindowStateChanger.Reset();
                    }

                    // Обновляем статус в хранилеще
                    saveEventsService.ChangeState(state);
                };

                // При изменении окошка вызываем delayWindowStateChanger!.Update
                _windowsHooks.OnOpenWindow += (process, window, url) =>
                {
                    delayWindowStateChanger!.Update(window, (process, window, url));
                };

                //throw new Exception("Test", new Exception("Test Inner"));

                // Через таймаут delayWindowStateChanger если окошко не изменилось вызовет ChangeActiveWindow
                delayWindowStateChanger.OnChange += (p, t) => saveEventsService.ChangeActiveWindow(t.Process, t.Title, t.Url);

                // Включаем мониторинг событий аудиодевайсов
                _audioDevicesHooks.Subscribe();

                // Включаем мониторинг переключния окошек
                _windowsHooks.Subscribe();

                if (trackingFeatureOptions.Value.EnableGlobalHooks)
                {
                    // Note: for the application hook, use the Hook.AppEvents() instead
                    _globalHooks = Hook.GlobalEvents();

                    _globalHooks.MouseMove += (_, _) => _userAfkStateMachine.ProcessEvent(EventType.ActiveEvent);
                    _globalHooks.MouseDownExt += (_, _) => _userAfkStateMachine.ProcessEvent(EventType.ActiveEvent);
                    _globalHooks.KeyPress += (_, _) => _userAfkStateMachine.ProcessEvent(EventType.ActiveEvent);
                }
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Error on initialize");
            }
        }

        private void BuildTrayMenu()
        {
            var folder = Directory.GetCurrentDirectory();

            trayIcon = new NotifyIcon()
            {
                Icon = new Icon($"icon.ico"),
                ContextMenuStrip = new ContextMenuStrip()
                {
                    Items =
                    {
                        new ToolStripMenuItem("EXIT", null, new EventHandler(Exit), "EXIT")
                    }
                },
                Visible = true
            };
        }

        [DllImport("kernel32.dll", SetLastError = true)]
        [return: MarshalAs(UnmanagedType.Bool)]
        static extern bool AllocConsole();

        private void Exit(object? sender, EventArgs e)
        {
            // Отписываемся от событий
            _windowsHooks?.Dispose();
            _globalHooks?.Dispose();

            // Звыершаем работу
            Application.Exit();
            Environment.Exit(0);
        }
    }
}

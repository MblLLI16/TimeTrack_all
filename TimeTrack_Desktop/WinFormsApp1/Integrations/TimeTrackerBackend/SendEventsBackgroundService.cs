using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Logging;
using TimeTracker.Data;

namespace TimeTracker.Integrations.TimeTrackerBackend
{
    public class SendEventsBackgroundService : IHostedService
    {
        private readonly ITimeTrackerStatisticClient _timeTrackerClient;
        private readonly SendEventsOptions _sendEventsOptions;
        private readonly ILogger<SendEventsBackgroundService> _logger;
        private readonly AppDBContext? _dBContext;

        public SendEventsBackgroundService(
            ITimeTrackerStatisticClient timeTrackerClient,  // Клиент для отправки статистики
            IServiceProvider sp,  // Провайдер сервисов
            SendEventsOptions sendEventsOptions,  // Опции отправки событий
            ILogger<SendEventsBackgroundService> logger)  // Логгер
        {
            _timeTrackerClient = timeTrackerClient;
            _sendEventsOptions = sendEventsOptions;
            _logger = logger;
            // Создаем область видимости сервиса и получаем экземпляр AppDBContext
            _dBContext = sp.CreateScope().ServiceProvider.GetService<AppDBContext>();
        }

        private readonly TimeSpan SendTimeOut = TimeSpan.FromSeconds(10);  // Таймаут отправки событий

        public async Task StartAsync(CancellationToken cancellationToken)
        {
            while (!cancellationToken.IsCancellationRequested)
            {
                await Task.Delay(SendTimeOut);  // Ждем таймаут перед следующей отправкой

                if (!_sendEventsOptions.SendEvents)  // Если не включена опция отправки событий, пропускаем итерацию
                {
                    continue;
                }

                try
                {
                    using var transaction = _dBContext!.Database.BeginTransaction();  // Начинаем транзакцию

                    var appSessions = _dBContext.AppSessions.ToList();  // Получаем список сессий приложения

                    if (!appSessions.Any())  // Если нет сессий, пропускаем итерацию
                    {
                        continue;
                    }

                    var isSend = _timeTrackerClient.TrySend(appSessions);  // Пытаемся отправить сессии

                    if (isSend)  // Если отправка успешна, удаляем сессии из базы данных и сохраняем изменения
                    {
                        _dBContext.RemoveRange(appSessions);
                        _dBContext.SaveChanges();
                    }

                    transaction.Commit();  // Фиксируем транзакцию
                }
                catch (Exception ex)  // Ловим исключения и записываем их в лог
                {
                    _logger.LogError(ex, "Ошибка при сохранении событий");
                }
            }
        }

        public async Task StopAsync(CancellationToken cancellationToken)
        {
        }
    }
}

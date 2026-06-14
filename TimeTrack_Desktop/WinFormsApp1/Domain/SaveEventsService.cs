
 using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Logging;
using TimeTracker.Data;
using TimeTracker.Data.Entities;

namespace TimeTracker.Domain
{
    public class SaveEventsService
    {
        public SaveEventsService(AppDBContext dBContext, ILogger<SaveEventsService> logger)
        {
            _dBContext = dBContext;
            _logger = logger;
        }

        // Заголовок текущего активного окна пользователя
        private string? Title { get; set; }

        // Состояние пользователя (активен, отсутствует и т.д.)
        private State? UserState { get; set; }

        // URL активной веб-страницы
        private string Url;

        // Имя процесса текущего активного окна пользователя
        private string? Process { get; set; }

        // Время начала текущей активности пользователя
        private DateTime? StartTime { get; set; }

        // Объект для синхронизации потоков при сохранении данных
        private object Locker = new object();

        // Контекст базы данных Entity Framework Core
        private readonly AppDBContext _dBContext;

        // Логгер для записи информационных, предупреждающих и ошибочных сообщений
        private readonly ILogger<SaveEventsService> _logger;

        /// <summary>
        /// Метод для сохранения полного состояния текущего активного окна пользователя в базу данных
        /// </summary>
        private void SaveFullState()
        {
            try
            {
                if (Process is null && Title is not null)
                {
                    _logger.LogWarning($"Процесс с заголовком: {Title} равен null");
                }

                // Если заголовок и процесс не равны null, создаем новую сущность AppSessionEntity
                if (Title != null && Process != null)
                {
                    _dBContext.AppSessions.Add(
                            new AppSessionEntity()
                            {
                                ActivityType = Url != null ? "WEBSITE" : "APPLICATION", // Тип активности (веб-сайт или приложение)
                                Url = Url, // URL активной веб-страницы
                                Title = Title, // Заголовок текущего активного окна пользователя
                                EndTime = DateTime.Now, // Время окончания текущей активности (текущее время)
                                StartTime = StartTime!.Value, // Время начала текущей активности
                                AppName = Process // Имя процесса текущего активного окна пользователя
                            }
                        );

                    _dBContext.SaveChanges(); // Сохраняем изменения в базу данных

                    _logger.LogInformation($"{Title}, {UserState} с {StartTime} по {DateTime.Now}"); // Записываем информационное сообщение о сохраненной активности пользователя
                    Title = null; // Сбрасываем заголовок текущей активности
                }
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Произошла ошибка при сохранении данных о событиях"); // Записываем ошибочное сообщение в случае возникновения исключения
            }
        }

        /// <summary>
        /// Метод для обработки изменения активного окна пользователя
        /// </summary>
        public void ChangeActiveWindow(string process, string title, string url)
        {
            lock (Locker) // Блокируем доступ к ресурсам других потоков во время выполнения метода
            {
                SaveFullState(); // Сохраняем полное состояние предыдущего активного окна пользователя

                Url = url; // Устанавливаем URL активной веб-страницы
                Process = process; // Устанавливаем имя процесса текущего активного окна пользователя
                StartTime = DateTime.Now; // Устанавливаем время начала текущей активности (текущее время)
                Title = title; // Устанавливаем заголовок текущего активного окна пользователя
                UserState = State.Active; // Устанавливаем состояние пользователя как "Активен"
            }
        }

        /// <summary>
        /// Метод для обработки изменения состояния пользователя
        /// </summary>
        public void ChangeState(State userState)
        {
            lock (Locker) // Блокируем доступ к ресурсам других потоков во время выполнения метода
            {
                UserState = userState; // Устанавливаем новое состояние пользователя

                if (userState is State.AFK) // Если состояние пользователя "Отсутствует"
                {
                    SaveFullState(); // Сохраняем полное состояние текущего активного окна пользователя
                }
            }
        }
    }
}

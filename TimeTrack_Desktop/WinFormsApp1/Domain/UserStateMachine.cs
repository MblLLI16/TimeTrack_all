
using Microsoft.Extensions.Options;
using TimeTracker.Tools;

namespace TimeTracker.Domain
{
    /// <summary>
    /// Перечисление возможных состояний пользователя.
    /// </summary>
    public enum State
    {
        Active,
        Passive,
        AFK
    }

    /// <summary>
    /// Перечисление возможных типов событий.
    /// </summary>
    public enum EventType
    {
        ActiveEvent,
        PassiveEvent,
        Timer
    }

    /// <summary>
    /// Класс конечного автомата состояний пользователя.
    /// </summary>
    public class UserStateMachine
    {
        private State currentState; // Текущее состояние пользователя
        private DateTime lastActiveTime; // Время последнего активного события
        private DateTime lastEventTime; // Время последнего события
        private readonly TimeSpan passiveTimeout; // Время таймаута для пассивного состояния
        private readonly TimeSpan afkTimeout; // Время таймаута для AFK состояния

        /// <summary>
        /// Событие, которое срабатывает при изменении состояния.
        /// </summary>
        public event Action<State> OnChangeState;

        public UserStateMachine(IScheduler scheduler, IOptions<ActivityTimeoutOptions> activityTimeoutOptions)
        {
            afkTimeout = TimeSpan.FromSeconds(activityTimeoutOptions.Value.AfkTimeOutSeconds); // Устанавливаем время таймаута для AFK состояния
            passiveTimeout = TimeSpan.FromSeconds(activityTimeoutOptions.Value.PassiveTimeOutSeconds); // Устанавливаем время таймаута для пассивного состояния

            currentState = State.AFK; // Начальное состояние пользователя - AFK
            lastActiveTime = DateTime.Now; // Время последнего активного события - текущее время
            lastEventTime = DateTime.Now; // Время последнего события - текущее время

            scheduler.Each(TimeSpan.FromSeconds(1), () => ProcessEvent(EventType.Timer)); // Каждую секунду обрабатываем событие таймера
        }

        /// <summary>
        /// Обработка события и изменение состояния пользователя в зависимости от типа события.
        /// </summary>
        /// <param name="eventType">Тип события.</param>
        public void ProcessEvent(EventType eventType)
        {
            var oldState = currentState; // Сохраняем текущее состояние пользователя

            switch (eventType)
            {
                case EventType.ActiveEvent: // Если событие активное, устанавливаем состояние Active и обновляем время последнего активного события и последнего события
                    currentState = State.Active;
                    lastActiveTime = DateTime.Now;
                    lastEventTime = DateTime.Now;
                    break;
                case EventType.PassiveEvent: // Если событие пассивное, проверяем время последнего активного события и если оно больше времени таймаута для пассивного состояния, устанавливаем состояние Passive и обновляем время последнего события
                    if (DateTime.Now - lastActiveTime > passiveTimeout)
                    {
                        currentState = State.Passive;
                        lastEventTime = DateTime.Now;
                    }
                    break;
                case EventType.Timer: // Если событие таймера, проверяем время последнего события и если оно больше времени таймаута для AFK состояния, устанавливаем состояние AFK
                    if (DateTime.Now - lastEventTime > afkTimeout)
                    {
                        currentState = State.AFK;
                    }
                    break;
                default: // Если тип события неизвестен, выбрасываем исключение
                    throw new ArgumentException("Invalid event type");
            }

            if (currentState != oldState) // Если состояние пользователя изменилось, вызываем событие OnChangeState
            {
                OnChangeState?.Invoke(currentState);
            }
        }

        /// <summary>
        /// Получение текущего состояния пользователя.
        /// </summary>
        /// <returns>Текущее состояние пользователя.</returns>
        public State GetCurrentState()
        {
            return currentState; // Возвращаем текущее состояние пользователя
        }
    }
}

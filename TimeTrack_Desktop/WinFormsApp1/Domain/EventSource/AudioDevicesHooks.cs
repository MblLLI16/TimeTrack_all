
using NAudio.CoreAudioApi;
using NAudio.CoreAudioApi.Interfaces;
using TimeTracker.Tools;

namespace TimeTracker.Domain.EventSource
{
    public class AudioDevicesHooks
    {
        private readonly IScheduler _scheduler; // Планировщик задач
        private readonly MMDeviceEnumerator _enumerator; // Перечислитель устройств

        // Событие для уведомления об действиях с аудиоустройствами
        public event Action<EventType> OnAudioDevicesAction;

        // Флаг, показывающий, подписаны ли мы на события или нет
        private bool IsSubscribed = false;

        public AudioDevicesHooks(IScheduler scheduler)
        {
            _scheduler = scheduler;
            _enumerator = new MMDeviceEnumerator();
        }

        // Метод для начала прослушивания действий с аудиоустройствами
        public void Subscribe()
        {
            if (IsSubscribed)
                return;

            IsSubscribed = true;

            _scheduler.Each(TimeSpan.FromSeconds(5), CheckActiveSessions); // Проверять активные сессии каждые 5 секунд
        }

        /// <summary>
        /// Метод для проверки активных сессий на аудиоустройствах
        /// </summary>
        private void CheckActiveSessions()
        {
            var devices = _enumerator.EnumerateAudioEndPoints(DataFlow.Render, DeviceState.Active); // Получаем список активных устройств

            foreach (var device in devices)
                CheckDeviceSessions(device); // Проверяем сессии каждого устройства
        }

        /// <summary>
        /// Метод для проверки активных сессий на конкретном устройстве
        /// </summary>
        /// <param name="device">Проверяемое устройство</param>
        private void CheckDeviceSessions(MMDevice device)
        {
            var sessions = device.AudioSessionManager.Sessions; // Получаем список сессий устройства

            for (int i = 0; i < sessions.Count; i++)
                if (IsSessionActive(sessions[i])) // Если сессия активна
                    NotifyAudioDevicesAction(); // Уведомляем об действии с аудиоустройством
        }

        // Метод для проверки, является ли сессия активной
        private bool IsSessionActive(AudioSessionControl session) => session.State == AudioSessionState.AudioSessionStateActive;

        // Метод для уведомления об действии с аудиоустройством
        private void NotifyAudioDevicesAction() => OnAudioDevicesAction?.Invoke(EventType.PassiveEvent);
    }
}

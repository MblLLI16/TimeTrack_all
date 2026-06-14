using Microsoft.Extensions.Logging;
using Microsoft.Extensions.Options;

namespace TimeTracker.Tools
{
    public class DelayStateChanger<T>
    {
        private readonly ILogger _logger;
        private string? CurrentState { get; set; }

        private readonly TimeSpan timeout;

        private T Item { get; set; }

        (string Name, DateTime AddTime)? switchData = null;

        public event Action<string, T> OnChange;

        public DelayStateChanger(IScheduler scheduler, IOptions<ActivityTimeoutOptions> activityTimeoutOptions, ILogger logger)
        {
            _logger = logger;
            timeout = TimeSpan.FromSeconds(activityTimeoutOptions.Value.ActivateWindowTimeoutSeconds);
            scheduler.Each(TimeSpan.FromSeconds(5), ProcessSwitch);
        }

        public void Reset()
        {
            Item = default!;
            CurrentState = null;
        }

        private void ProcessSwitch()
        {
            try
            {
                if (switchData is null)
                {
                    return;
                }

                var item = switchData!.Value;

                if (item.AddTime > DateTime.Now - timeout && item.Name != CurrentState)
                {
                    CurrentState = item.Name;

                    //Console.WriteLine($"Open Window - {item.Name}");

                    OnChange?.Invoke(CurrentState, Item);

                    switchData = null;
                }
            }
            catch (Exception e)
            {
                _logger.LogError(e, "error on delay state change");
            }
        }

        public void Update(string window, T item)
        {
            Item = item;
            //Console.WriteLine(window);
            switchData = (window, DateTime.Now);
        }
    }
}

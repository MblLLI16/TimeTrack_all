namespace TimeTracker.Tools
{
    public class Scheduler : IScheduler
    {
        private Dictionary<TimeSpan, List<Action>> actions = new Dictionary<TimeSpan, List<Action>>();

        public void Each(TimeSpan ts, Action action)
        {
            if (!actions.TryGetValue(ts, out var act))
            {
                actions.Add(ts, new List<Action>());

                Task.Run(async () =>
                {
                    while (true)
                    {
                        await Task.Delay(ts);

                        var toCall = actions[ts];

                        foreach (var action in toCall)
                        {
                            try
                            {
                                action();
                            }
                            catch
                            {
                            }
                        }
                    }
                });

            }

            actions[ts].Add(action);
        }
    }
}

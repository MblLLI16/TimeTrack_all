namespace TimeTracker.Tools
{
    public interface IScheduler
    {
        void Each(TimeSpan ts, Action action);
    }
}
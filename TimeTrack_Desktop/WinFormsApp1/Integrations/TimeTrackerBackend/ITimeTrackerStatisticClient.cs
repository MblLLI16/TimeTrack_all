using TimeTracker.Data.Entities;

namespace TimeTracker.Integrations.TimeTrackerBackend
{
    public interface ITimeTrackerStatisticClient
    {
        public bool TrySend(IEnumerable<AppSessionEntity> appSessions);
    }
}

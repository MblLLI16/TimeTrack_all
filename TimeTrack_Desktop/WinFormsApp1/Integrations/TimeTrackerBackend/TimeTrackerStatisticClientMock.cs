using TimeTracker.Data.Entities;

namespace TimeTracker.Integrations.TimeTrackerBackend
{
    public class TimeTrackerStatisticClientMock : ITimeTrackerStatisticClient
    {
        public bool TrySend(IEnumerable<AppSessionEntity> appSessions)
        {
            return true;
        }
    }
}

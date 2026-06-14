namespace TimeTracker.Data.Entities
{
    public class AppSessionEntity
    {
        public string? Url { get; set; }
        public string ActivityType { get; set; }
        public string AppName { get; set; }
        public string Title { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime EndTime { get; set; }
    }
}

using Microsoft.EntityFrameworkCore;
using TimeTracker.Data.Entities;

namespace TimeTracker.Data
{
    public class AppDBContext : DbContext
    {
        public DbSet<AppSessionEntity> AppSessions { get; set; }

        protected override void OnModelCreating(ModelBuilder modelBuilder)
        {
            modelBuilder.Entity<AppSessionEntity>().HasKey(x => new { x.Title, x.AppName, x.EndTime, x.StartTime });
        }

        protected override void OnConfiguring(DbContextOptionsBuilder optionsBuilder)
        {
            optionsBuilder.UseSqlite("Filename=Sessions.db");
        }
    }
}

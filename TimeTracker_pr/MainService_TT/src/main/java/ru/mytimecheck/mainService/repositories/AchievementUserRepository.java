package ru.mytimecheck.mainService.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.entities.AchievementUser;
import ru.mytimecheck.mainService.models.entities.User;

import java.util.List;
import java.util.UUID;

public interface AchievementUserRepository extends JpaRepository<AchievementUser, Long> {

    @Query("""
        SELECT new ru.mytimecheck.mainService.models.entities.AchievementUser(
            u,
            ach,
            COALESCE(SUM(da.duration), 0),
            ach.duration,
            CURRENT_TIMESTAMP
        )
        FROM User u
        JOIN Achievement ach ON ach.id = :achievementId
        LEFT JOIN DesktopActivity da ON u.id = da.user.id 
                                     AND da.activity.id IN (
                                         SELECT a.id 
                                         FROM Activity a 
                                         WHERE a.activityCategory IN elements(ach.categoryList)
                                     )
                                     AND da.startTime >= ach.createTime
        LEFT JOIN AchievementUser au ON au.user = u AND au.achievement = ach
        WHERE ach.id = :achievementId
        AND (au IS NULL OR au.received = false)
        GROUP BY u, ach
    """)
    List<AchievementUser> getAchievementProgressForUsers(@Param("achievementId") UUID achievementId);

    AchievementUser findByUserAndAchievement(User user, Achievement achievement);

    List<AchievementUser> findAllByUser_IdOrderByAchievement_createTimeAsc(UUID id);
}
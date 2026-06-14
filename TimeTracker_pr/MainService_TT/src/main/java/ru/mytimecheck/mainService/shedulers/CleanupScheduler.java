package ru.mytimecheck.mainService.shedulers;

import lombok.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.enums.AchievementType;
import ru.mytimecheck.mainService.repositories.AcceptCodeRepo;
import ru.mytimecheck.mainService.repositories.AchievementRepo;
import ru.mytimecheck.mainService.services.UserAchievementService;
import ru.mytimecheck.mainService.services.UserStatisticsService;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * @author Vladimir Krasnov
 */
@Component
@RequiredArgsConstructor
public class CleanupScheduler {
    private final AcceptCodeRepo acceptCodeRepository;
    private final UserStatisticsService userStatisticsService;
    private final UserAchievementService userAchievementService;
    private final AchievementRepo achievementRepo;

    @Scheduled(fixedRate = 60 * 1000) //60 sec
    @Transactional
    public void cleanupExpiredCodes() {
        OffsetDateTime cutoffTime = OffsetDateTime.now().minusMinutes(15);
        acceptCodeRepository.deleteByCreateTimeBefore(cutoffTime);
    }

    @Scheduled(fixedRate = 10 * 1000) // Выполнять каждые 10 секунд
    public void updateStatistic() {
        userStatisticsService.updateUsersStatistics();
    }

    @Scheduled(fixedRate = 60 * 1000) // Выполнять каждые 60 секунд
    public void updateAchievements() {
        achievementRepo.findAllByAchievementType(AchievementType.TARGET_CATEGORY)
                .stream().map(Achievement::getId)
                .forEach(userAchievementService::updateAchievementProgress);
    }
}

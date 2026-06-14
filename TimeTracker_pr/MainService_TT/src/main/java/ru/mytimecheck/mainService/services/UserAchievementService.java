package ru.mytimecheck.mainService.services;

import lombok.*;
import org.springframework.stereotype.Service;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.entities.AchievementUser;
import ru.mytimecheck.mainService.models.entities.UserInventory;
import ru.mytimecheck.mainService.repositories.AchievementRepo;
import ru.mytimecheck.mainService.repositories.AchievementUserRepository;
import ru.mytimecheck.mainService.repositories.UserInventoryRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserAchievementService {
    private final AchievementUserRepository achievementUserRepo;
    private final AchievementRepo achievementRepository; // добавьте этот репозиторий
    private final UserInventoryRepository userInventoryRepository;

    public void updateAchievementProgress(UUID achievementId) {
        // Получаем список новых данных
        List<AchievementUser> newAchievements = achievementUserRepo.getAchievementProgressForUsers(achievementId);

        for (AchievementUser newAchievement : newAchievements) {
            // Проверяем, существует ли уже такая запись в базе данных
            AchievementUser existingAchievement = achievementUserRepo.findByUserAndAchievement(
                    newAchievement.getUser(),
                    newAchievement.getAchievement()
            );

            if (existingAchievement != null) {
                // Обновляем существующую запись
                existingAchievement.setUserDuration(newAchievement.getUserDuration());
                existingAchievement.setAchievementDuration(newAchievement.getAchievementDuration());
                existingAchievement.setTime(newAchievement.getTime());

                // Проверяем, достиг ли пользователь цели
                if (existingAchievement.getUserDuration() >= existingAchievement.getAchievementDuration()) {
                    existingAchievement.setReceived(true);
                    existingAchievement.setRewardDiamonds(existingAchievement.getAchievement().getRewardDiamonds());

                    // Добавляем бриллианты в инвентарь пользователя
                    UserInventory inventory = existingAchievement.getUser().getUserInventory();
                    inventory.setDiamonds(inventory.getDiamonds() + existingAchievement.getRewardDiamonds());
                    userInventoryRepository.save(inventory);
                }
                achievementUserRepo.saveAndFlush(existingAchievement);
            } else {
                // Создаем новую запись
                if (newAchievement.getUserDuration() >= newAchievement.getAchievementDuration()) {
                    newAchievement.setReceived(true);
                    newAchievement.setRewardDiamonds(newAchievement.getAchievement().getRewardDiamonds());

                    // Добавляем бриллианты в инвентарь пользователя
                    UserInventory inventory = newAchievement.getUser().getUserInventory();
                    inventory.setDiamonds(inventory.getDiamonds() + newAchievement.getRewardDiamonds());
                    userInventoryRepository.save(inventory);
                }
                achievementUserRepo.saveAndFlush(newAchievement);
            }
        }
    }
}

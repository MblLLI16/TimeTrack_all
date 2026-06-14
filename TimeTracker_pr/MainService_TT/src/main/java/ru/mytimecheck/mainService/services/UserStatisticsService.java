package ru.mytimecheck.mainService.services;

import jakarta.persistence.EntityManager;
import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.entities.UserStatistics;
import ru.mytimecheck.mainService.models.enums.UserFreezeStatus;
import ru.mytimecheck.mainService.repositories.UserRepo;
import ru.mytimecheck.mainService.repositories.UserStatisticsRepo;

import java.time.Duration;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class UserStatisticsService {
    private final UserStatisticsRepo userStatisticsRepo;
    private final UserRepo userRepo;
    private final EntityManager entityManager;

    @Transactional
    public User useFreeze(User u){
        User creator = entityManager.merge(u);
        Integer fr = creator.getUserInventory().getFreezing();
        if(fr > 0) {
            if(creator.getUserStatistics().getFreezeStatus() == UserFreezeStatus.NOT_ACTIVE) {
                creator.getUserStatistics().setFreezeStatus(UserFreezeStatus.ACTIVE);
                creator.getUserStatistics().setFreezeTill(OffsetDateTime.now().plusHours(24));
                creator.getUserInventory().setFreezing(fr - 1);
            }else throw new GeneralException(409, "Freeze already active");
        }else throw new GeneralException(409, "Less than 1 freezer");
        return userRepo.save(creator);
    }

    @Transactional
    public User buyFreeze(User u){
        User creator = entityManager.merge(u);
        Integer fr = creator.getUserInventory().getFreezing();
        Integer diam = creator.getUserInventory().getDiamonds();
        if(diam >= 200) {
            creator.getUserInventory().setDiamonds(diam-200);
            creator.getUserInventory().setFreezing(fr + 1);
        }else throw new GeneralException(409, "Not enough diamonds");
        return userRepo.save(creator);
    }


    public UserStatistics updateUserStatistics(UserStatistics userStatistics) {
        OffsetDateTime now = OffsetDateTime.now();
        // Если статус заморозки активен
        if (userStatistics.getFreezeStatus() == UserFreezeStatus.ACTIVE) {
            // Устанавливаем lastActivity на время окончания заморозки
            userStatistics.setLastActivity(userStatistics.getFreezeTill());

            // Если заморозка истекла, сбрасываем статус заморозки
            if (now.isAfter(userStatistics.getFreezeTill())) {
                userStatistics.setFreezeStatus(UserFreezeStatus.NOT_ACTIVE);
            }
        }

        // Проверяем, если заморозка не активна и есть новая активность
        if (userStatistics.getFreezeStatus() == UserFreezeStatus.NOT_ACTIVE) {
            // Рассчитываем разницу во времени между последней проверкой и текущим временем
            Duration durationSinceLastCheck = Duration.between(userStatistics.getLastShockModeCheck(), now);
            Duration durationSinceLastActivity = Duration.between(userStatistics.getLastActivity(), now);
            // Если прошло более суток (24 часа), сбрасываем длительность активности
            if (durationSinceLastActivity.toHours() >= 24) {
                userStatistics.setDurationOfShockMode(0L);
            } else {
                // Если прошло менее суток, увеличиваем длительность активности на время с последней активности до текущего момента
                userStatistics.setDurationOfShockMode(
                        userStatistics.getDurationOfShockMode() + durationSinceLastCheck.toMillis()
                );
            }
        }

        // Обновляем время последней проверки активности
        userStatistics.setLastShockModeCheck(now);

        // Сохраняем изменения
        return userStatisticsRepo.save(userStatistics);
    }

    public void updateUsersStatistics(){
        userStatisticsRepo.findAll().forEach(this::updateUserStatistics);
    }
}

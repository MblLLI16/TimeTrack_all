package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.enums.AchievementType;

import java.util.Set;
import java.util.UUID;

public interface AchievementRepo extends JpaRepository<Achievement, UUID> {

    Set<Achievement> findAllByAchievementType(AchievementType achievementType);
}

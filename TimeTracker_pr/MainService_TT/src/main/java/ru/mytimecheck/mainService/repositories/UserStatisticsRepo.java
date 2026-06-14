package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.UserStatistics;

public interface UserStatisticsRepo extends JpaRepository<UserStatistics, Long> {
}

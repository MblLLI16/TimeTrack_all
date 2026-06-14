package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.mytimecheck.mainService.models.entities.DesktopActivity;
import ru.mytimecheck.mainService.models.models.responses.DesktopActivityResultDtoRes;

import java.util.List;
import java.util.UUID;

public interface DesktopActivityRepo extends JpaRepository<DesktopActivity, Long> {

    @Query("SELECT new ru.mytimecheck.mainService.models.models.responses.DesktopActivityResultDtoRes(a.activity.activityCategory, SUM(a.duration)) " +
            "FROM DesktopActivity a " +
            "WHERE a.user.id = :userId " +
            "GROUP BY a.activity.activityCategory")
    List<DesktopActivityResultDtoRes> findGroupedActivitiesByUserId(@Param("userId") UUID userId);
}

package ru.mytimecheck.mainService.services;

import jakarta.persistence.EntityManager;
import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mytimecheck.mainService.models.entities.Activity;
import ru.mytimecheck.mainService.models.entities.DesktopActivity;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.models.requests.UploadDesktopActivityReqDto;
import ru.mytimecheck.mainService.models.models.responses.DesktopActivityResultDtoRes;
import ru.mytimecheck.mainService.repositories.DesktopActivityRepo;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DesktopActivityService {
    private final DesktopActivityRepo desktopActivityRepo;
    private final EntityManager entityManager;
    private final ActivityService activityService;

    @Transactional
    public List<DesktopActivity> handleDesktopActivity(List<UploadDesktopActivityReqDto> req, User user){
        User u = entityManager.merge(user);
        List<DesktopActivity> list = req.stream()
                .map(o-> {
                    Activity a = activityService.handleActivity(o);
                    return DesktopActivity.builder()
                            .user(u)
                            .activityType(o.getActivityType())
                            .title(o.getTitle())
                            .activity(a)
                            .duration(Duration.between(o.getStartTime(), o.getEndTime()).toMillis())
                            .startTime(o.getStartTime())
                            .endTime(o.getEndTime())
                            .build();
                })
                .toList();
        u.getUserStatistics().setLastActivity(OffsetDateTime.now());
        return desktopActivityRepo.saveAll(list);
    }

    public List<DesktopActivityResultDtoRes> calculateActivitiesByUser(User user){
        return desktopActivityRepo.findGroupedActivitiesByUserId(user.getId());
    }
}

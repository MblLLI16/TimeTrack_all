package ru.mytimecheck.mainService.services;

import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.models.entities.Activity;
import ru.mytimecheck.mainService.models.entities.DesktopActivity;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;
import ru.mytimecheck.mainService.models.enums.ActivityType;
import ru.mytimecheck.mainService.models.models.requests.ActivityCategoryUpdateReq;
import ru.mytimecheck.mainService.models.models.requests.UploadDesktopActivityReqDto;
import ru.mytimecheck.mainService.repositories.ActivityRepo;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final ActivityRepo activityRepo;
    public boolean existsByAppName(String appName){
        return activityRepo.existsByAppName(appName);
    }
    public boolean existsByUrl(String url){
        return activityRepo.existsByUrl(url);
    }
    public Activity findById(Long id){
        return activityRepo.findById(id)
                .orElseThrow(()-> new GeneralException(409, "Activity not found"));
    }
    public Activity findByAppName(String appName){
        return activityRepo.findByAppName(appName)
                .orElseThrow(()-> new GeneralException(409, "Activity not found"));
    }
    public Activity findByUrl(String url){
        return activityRepo.findByUrl(url)
                .orElseThrow(()-> new GeneralException(409, "Activity not found"));
    }

    public Page<Activity> getActivities(Specification<Activity> spec, Pageable pageable){
        return activityRepo.findAll(spec, pageable);
    }

    public Activity updateCategoryOfActivity(Long id, ActivityCategory category){
        Activity a = findById(id);
        a.setActivityCategory(category);
        a.setConfirmed(true);
        return activityRepo.save(a);
    }

    public Activity handleActivity(UploadDesktopActivityReqDto da){
        ActivityType activityType = da.getActivityType();
        switch (activityType) {
            case WEBSITE -> {
                Activity a = new Activity();
                String url = da.getUrl();
                if(!existsByUrl(url)){
                    a.setActivityType(ActivityType.WEBSITE);
                    a.setUrl(url);
                    return activityRepo.save(a);
                }else return findByUrl(url);
            }
            case APPLICATION -> {
                    Activity a = new Activity();
                    String appName = da.getAppName();
                    if(!existsByAppName(appName)){
                        a.setActivityType(ActivityType.APPLICATION);
                        a.setAppName(appName);
                        return activityRepo.save(a);
                    }else return findByAppName(appName);
            }
            default -> throw new GeneralException(500, "Bad activity type - " + activityType);
        }
    }
}

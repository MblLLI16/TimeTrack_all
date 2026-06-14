package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.Activity;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;
import ru.mytimecheck.mainService.models.enums.ActivityType;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivityDtoRes {
    private Long id;
    private ActivityType activityType;
    private ActivityCategory activityCategory;
    private String appName;
    private String url;
    private OffsetDateTime time;
    private Boolean confirmed;

    public static ActivityDtoRes mapFromEntity(Activity activity) {
        return ActivityDtoRes.builder()
                .id(activity.getId())
                .activityType(activity.getActivityType())
                .activityCategory(activity.getActivityCategory())
                .appName(activity.getAppName())
                .url(activity.getUrl())
                .time(activity.getTime())
                .confirmed(activity.getConfirmed())
                .build();
    }
}

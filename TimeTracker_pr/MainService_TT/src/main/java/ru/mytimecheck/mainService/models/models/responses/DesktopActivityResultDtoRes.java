package ru.mytimecheck.mainService.models.models.responses;

import lombok.*;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;

import java.time.Duration;

@Data
@Builder
@NoArgsConstructor
public class DesktopActivityResultDtoRes {
    private ActivityCategory activityCategory;
    private Long duration;
    public DesktopActivityResultDtoRes(ActivityCategory activityCategory, Long duration) {
        this.activityCategory = activityCategory;
        this.duration = duration;
    }
}

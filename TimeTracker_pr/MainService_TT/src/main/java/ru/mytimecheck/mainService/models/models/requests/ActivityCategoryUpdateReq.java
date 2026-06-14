package ru.mytimecheck.mainService.models.models.requests;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityCategoryUpdateReq {
    @NotNull(message = "activityId cant be null")
    private Long activityId;
    @NotNull(message = "activityCategory cant be null")
    private ActivityCategory activityCategory;
}

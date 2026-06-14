package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.enums.AchievementType;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AchievementDtoRes {
    private UUID id;
    private String name;
    private String description;
    private Long duration;
    private Integer rewardDiamonds;
    private AchievementType achievementType;
    private Set<ActivityCategory> categoryList;

    private static AchievementDtoResBuilder basicMapping(Achievement a){
        return AchievementDtoRes.builder()
                .id(a.getId())
                .name(a.getName())
                .description(a.getDescription())
                .duration(a.getDuration())
                .rewardDiamonds(a.getRewardDiamonds())
                .achievementType(a.getAchievementType())
                .categoryList(a.getCategoryList());
    }

    public static AchievementDtoRes mapFromEntity(Achievement a){
        return basicMapping(a).build();
    }
    public static AchievementDtoRes mapFromEntitySimplified(Achievement a){
        return basicMapping(a).build();
    }
}

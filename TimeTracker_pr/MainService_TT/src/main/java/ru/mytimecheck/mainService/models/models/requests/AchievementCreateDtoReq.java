package ru.mytimecheck.mainService.models.models.requests;

import lombok.*;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.enums.AchievementType;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;

import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchievementCreateDtoReq {
    private String name;
    private String description;
    private AchievementType achievementType;
    private Long duration;
    private Integer rewardDiamonds;
    private Set<ActivityCategory> categoryList;

    public Achievement mapToEntity() {
        if(achievementType == AchievementType.TARGET_ACTIVITY){
            throw new GeneralException(409, "Это на будущее, пока забей");
        }
        Achievement achievement = new Achievement();
        achievement.setName(name);
        achievement.setDescription(description);
        achievement.setAchievementType(achievementType);
        achievement.setDuration(duration);
        achievement.setRewardDiamonds(rewardDiamonds);
        achievement.setCategoryList(categoryList);
        return achievement;
    }

}

package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Basic;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.AchievementUser;
import ru.mytimecheck.mainService.utils.Formatter;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserAchievementDto {
    private AchievementDtoRes achievement;
    private Long userDuration;
    private Long achievementDuration;
    private Boolean received;
    private Integer rewardDiamonds;
    private String time;

    private static UserAchievementDtoBuilder basicMapping(AchievementUser a){
        return UserAchievementDto.builder()
                .achievement(AchievementDtoRes.mapFromEntitySimplified(a.getAchievement()))
                .userDuration(a.getUserDuration())
                .achievementDuration(a.getAchievementDuration())
                .received(a.getReceived())
                .rewardDiamonds(a.getRewardDiamonds())
                .time(a.getTime().format(Formatter.formatter));
    }

    public static UserAchievementDto mapFromEntity(AchievementUser a){
        UserAchievementDtoBuilder builder = basicMapping(a);
        return builder.build();
    }

}

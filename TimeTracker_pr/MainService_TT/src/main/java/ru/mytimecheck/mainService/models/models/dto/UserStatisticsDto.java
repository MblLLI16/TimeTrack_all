package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Basic;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.UserStatistics;
import ru.mytimecheck.mainService.models.enums.UserFreezeStatus;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserStatisticsDto {
    private UserFreezeStatus freezeStatus;
    private OffsetDateTime freezeTill;
    private Long durationOfShockMode;

    public static UserStatisticsDto mapFromEntity(UserStatistics u){
        return UserStatisticsDto.builder()
                .freezeStatus(u.getFreezeStatus())
                .freezeTill(u.getFreezeTill())
                .durationOfShockMode(u.getDurationOfShockMode())
                .build();
    }
}

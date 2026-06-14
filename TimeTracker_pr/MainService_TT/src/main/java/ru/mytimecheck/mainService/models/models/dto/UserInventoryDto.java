package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.UserInventory;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserInventoryDto {
    private Integer diamonds;

    private Integer freezing;

    public static UserInventoryDto mapFromEntity(UserInventory u){
        return UserInventoryDto.builder()
                .diamonds(u.getDiamonds())
                .freezing(u.getFreezing())
                .build();
    }
}

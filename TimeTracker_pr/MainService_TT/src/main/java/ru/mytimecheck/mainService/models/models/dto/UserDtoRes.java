package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.enums.UserType;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDtoRes {
    private UUID id;
    private String username;
    private String name;
    private String middleName;
    private String surname;
    private UserType userType;
    private UserInventoryDto userInventory;
    private UserStatisticsDto userStatistics;
    public static UserDtoRes mapFromEntity(User u){
        return UserDtoRes.builder()
                .id(u.getId())
                .username(u.getUsername())
                .name(u.getName())
                .middleName(u.getMiddleName())
                .surname(u.getSurname())
                .userType(u.getUserType())
                .userInventory(UserInventoryDto.mapFromEntity(u.getUserInventory()))
                .userStatistics(UserStatisticsDto.mapFromEntity(u.getUserStatistics()))
                .build();
    }
}

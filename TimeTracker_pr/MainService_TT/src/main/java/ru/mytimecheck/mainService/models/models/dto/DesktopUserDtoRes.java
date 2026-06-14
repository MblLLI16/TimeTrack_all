package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.enums.UserType;
import ru.mytimecheck.mainService.utils.Formatter;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DesktopUserDtoRes {
    private UUID id;
    private String username;
    private String name;
    private String middleName;
    private String surname;
    private UserType userType;
    private String createTime;

    public static DesktopUserDtoRes mapFromEntity(User u){
        DesktopUserDtoRes res = DesktopUserDtoRes.builder()
                .id(u.getId())
                .username(u.getUsername())
                .name(u.getName())
                .middleName(u.getMiddleName())
                .surname(u.getSurname())
                .userType(UserType.ROLE_USER)
                .createTime(u.getCreateTime().format(Formatter.formatter))
                .build();
        return res;
    }
}

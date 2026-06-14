package ru.timetracker.authorizationserver.models.models.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JwtTokenDtoRes {
    private String access;
    private String refresh;
    private String desktopToken;
}

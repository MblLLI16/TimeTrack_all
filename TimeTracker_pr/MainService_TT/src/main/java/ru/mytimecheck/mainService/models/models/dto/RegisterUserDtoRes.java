package ru.mytimecheck.mainService.models.models.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import lombok.*;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterUserDtoRes {
    @JsonUnwrapped
    private UserDtoRes user;
    private JwtTokenDtoRes jwtTokens;
}

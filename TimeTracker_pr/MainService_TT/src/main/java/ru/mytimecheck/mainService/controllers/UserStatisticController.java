package ru.mytimecheck.mainService.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.models.models.dto.UserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.UpdateUserDtoReq;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.UserStatisticsService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "User statistic API", description = "")
public class UserStatisticController {
    private final UserStatisticsService userStatisticsService;

    @Operation(summary = "Применить заморозку")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_USER")
    @PostMapping("/user/me/use-freeze")
    public ResponseEntity<UserDtoRes> userFreeze(@AuthenticationPrincipal CustomUserDetails customUserDetails){
        UserDtoRes res = UserDtoRes.mapFromEntity(userStatisticsService.useFreeze(customUserDetails.getUser()));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

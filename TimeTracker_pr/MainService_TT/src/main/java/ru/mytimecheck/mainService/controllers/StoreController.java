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
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mytimecheck.mainService.models.models.dto.UserDtoRes;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.UserStatisticsService;
@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Store API", description = "")
public class StoreController {
    private final UserStatisticsService userStatisticsService;

    @Operation(summary = "Купить заморозку")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_USER")
    @PostMapping("/store/buy-freeze")
    public ResponseEntity<UserDtoRes> buyFreeze(@AuthenticationPrincipal CustomUserDetails customUserDetails){
        UserDtoRes res = UserDtoRes.mapFromEntity(userStatisticsService.buyFreeze(customUserDetails.getUser()));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

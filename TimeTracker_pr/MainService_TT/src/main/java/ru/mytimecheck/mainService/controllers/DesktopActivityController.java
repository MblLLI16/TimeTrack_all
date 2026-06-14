package ru.mytimecheck.mainService.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.models.entities.DesktopActivity;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.models.requests.UploadDesktopActivityReqDto;
import ru.mytimecheck.mainService.models.models.responses.DesktopActivityResultDtoRes;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.ActivityService;
import ru.mytimecheck.mainService.services.DesktopActivityService;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * @author Vladimir Krasnov
 */
@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Desktop activity API", description = "")
public class DesktopActivityController {

    private final DesktopActivityService desktopActivityService;

    @Operation(summary = "Выгрузить активность десктопа")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_USER")
    @PostMapping("/desktop-activity")
    public ResponseEntity<?> postDesktopActivity(@RequestBody @Valid List<UploadDesktopActivityReqDto> req,
                                                          @AuthenticationPrincipal CustomUserDetails customUserDetails){
        List<DesktopActivity> desktopActivity = desktopActivityService.handleDesktopActivity(req, customUserDetails.getUser());
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }

    @Operation(summary = "Получить анализ активности")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_USER")
    @GetMapping("/desktop-activity")
    public ResponseEntity<List<DesktopActivityResultDtoRes>> getDesktopActivity(@RequestParam(required = false) OffsetDateTime timeFrom,
                                                @RequestParam(required = false) OffsetDateTime timeTo,
                                                @AuthenticationPrincipal CustomUserDetails customUserDetails){
        List<DesktopActivityResultDtoRes> res = desktopActivityService.calculateActivitiesByUser(customUserDetails.getUser());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

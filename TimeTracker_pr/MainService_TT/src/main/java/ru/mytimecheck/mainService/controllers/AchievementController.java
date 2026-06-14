package ru.mytimecheck.mainService.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.models.models.dto.AchievementDtoRes;
import ru.mytimecheck.mainService.models.models.dto.DesktopUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.AchievementCreateDtoReq;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.AchievementService;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Achievement API", description = "")
public class AchievementController {

    private final AchievementService achievementService;
    @Operation(summary = "Получить все ачивки")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @GetMapping("/achievements")
    public ResponseEntity<Page<AchievementDtoRes>> getAchievements(@PageableDefault Pageable pageable){
        Page<AchievementDtoRes> res = achievementService.getAchievements(pageable).map(AchievementDtoRes::mapFromEntitySimplified);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

    @Operation(summary = "Получить ачивку по айди")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @GetMapping("/achievement/{id}")
    public ResponseEntity<AchievementDtoRes> getAchievement(@PathVariable UUID id){
        AchievementDtoRes res = AchievementDtoRes.mapFromEntity(achievementService.findById(id));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

    @Operation(summary = "Создать ачивку")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_SYSTEM_ADMIN")
    @PostMapping("/achievements")
    public ResponseEntity<AchievementDtoRes> createAchievement(@RequestBody AchievementCreateDtoReq req){
        AchievementDtoRes res = AchievementDtoRes.mapFromEntity(achievementService.createAchievement(req));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

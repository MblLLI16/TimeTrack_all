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
import ru.mytimecheck.mainService.models.models.dto.UserAchievementDto;
import ru.mytimecheck.mainService.models.models.dto.UserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.UpdateUserDtoReq;
import ru.mytimecheck.mainService.repositories.AchievementUserRepository;
import ru.mytimecheck.mainService.security.CustomUserDetails;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "User achievement API", description = "")
public class UserAchievementController {
    private final AchievementUserRepository repo;

    @Operation(summary = "Получить прогресс по своим ачивкам")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_USER")
    @GetMapping("/user/me/achievements")
    public ResponseEntity<List<UserAchievementDto>> getProgress(@AuthenticationPrincipal CustomUserDetails customUserDetails){
        List<UserAchievementDto> res = repo.findAllByUser_IdOrderByAchievement_createTimeAsc(customUserDetails.getUser().getId())
                .stream().map(UserAchievementDto::mapFromEntity).toList();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

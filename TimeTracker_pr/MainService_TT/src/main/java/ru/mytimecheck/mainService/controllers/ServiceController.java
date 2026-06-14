package ru.mytimecheck.mainService.controllers

;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.models.entities.AchievementUser;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.models.requests.CreateUserDto;
import ru.mytimecheck.mainService.repositories.AchievementUserRepository;
import ru.mytimecheck.mainService.services.UserAchievementService;
import ru.mytimecheck.mainService.services.UserService;
import ru.mytimecheck.mainService.utils.JsonConverter;

import java.util.List;
import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Service API", description = "")
public class ServiceController {
    private final UserService userService;

    @Operation(summary = "Service method")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @PostMapping("/auth/service/user")
    public ResponseEntity<?> createNewUser(@RequestBody @Valid CreateUserDto req){
        User user = userService.createNewUser(req);
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }

    private final UserAchievementService userAchievementService;
    @Operation(summary = "Test")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @PostMapping("/auth/service/test")
    public ResponseEntity<?> test(@RequestParam UUID achievementId){
        userAchievementService.updateAchievementProgress(achievementId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .build();
    }
}

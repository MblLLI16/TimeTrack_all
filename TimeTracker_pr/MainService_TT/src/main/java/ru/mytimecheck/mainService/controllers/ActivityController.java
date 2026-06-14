package ru.mytimecheck.mainService.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.exceptions.AppError;
import ru.mytimecheck.mainService.models.entities.Activity;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;
import ru.mytimecheck.mainService.models.enums.ActivityType;
import ru.mytimecheck.mainService.models.models.dto.ActivityDtoRes;
import ru.mytimecheck.mainService.models.models.dto.RegisterUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.ActivityCategoryUpdateReq;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.ActivityService;
import ru.mytimecheck.mainService.specifications.ActivitySpecifications;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Activity API", description = "")
public class ActivityController {
    private final ActivityService activityService;
    @Operation(summary = "Получить все активности")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_SYSTEM_ADMIN")
    @GetMapping("/activity")
    public ResponseEntity<Page<ActivityDtoRes>> getActivities(
            @RequestParam(required = false) ActivityType activityType,
            @RequestParam(required = false) ActivityCategory activityCategory,
            @RequestParam(required = false) String appName,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) Boolean confirmed,
            @RequestParam(required = false) OffsetDateTime startTime,
            @RequestParam(required = false) OffsetDateTime endTime,
            @PageableDefault Pageable pageable) {

        Specification<Activity> spec = Specification.where(ActivitySpecifications.hasActivityType(activityType))
                .and(ActivitySpecifications.hasActivityCategory(activityCategory))
                .and(ActivitySpecifications.appNameLikeIgnoreCase(appName))
                .and(ActivitySpecifications.urlLikeIgnoreCase(url))
                .and(ActivitySpecifications.isConfirmed(confirmed))
                .and(ActivitySpecifications.timeBetween(startTime, endTime));

        Page<ActivityDtoRes> res = activityService.getActivities(spec, pageable).map(ActivityDtoRes::mapFromEntity);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

    @Operation(summary = "Присвоить категорию активности")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_SYSTEM_ADMIN")
    @PostMapping("/activity/{id}")
    public ResponseEntity<ActivityDtoRes> updateCategoryOfActivity(@PathVariable Long id,
                                                                         @RequestParam ActivityCategory activityCategory,
                                                                         @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        ActivityDtoRes res = ActivityDtoRes.mapFromEntity(activityService.updateCategoryOfActivity(id, activityCategory));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

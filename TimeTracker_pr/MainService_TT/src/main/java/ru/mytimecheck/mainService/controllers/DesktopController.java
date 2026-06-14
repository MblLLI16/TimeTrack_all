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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.mytimecheck.mainService.exceptions.AppError;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.models.requests.CreateNewDesktopUserReqDto;
import ru.mytimecheck.mainService.models.models.dto.DesktopUserDtoRes;
import ru.mytimecheck.mainService.models.models.dto.UserDtoRes;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.UserService;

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
@Tag(name = "Desktop API", description = "")
public class DesktopController {
    private final UserService userService;

    @Operation(summary = "Получить всех десктоп юзеров")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_ORGANIZATION_ADMIN")
    @GetMapping("/desktop-user")
    public ResponseEntity<List<DesktopUserDtoRes>> getDesktops(@AuthenticationPrincipal CustomUserDetails customUserDetails){
        List<DesktopUserDtoRes> res = userService.getDesktopUsers(customUserDetails.getUser());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

    @Operation(summary = "Добавить десктопного юзера")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Username exists",
                    content = {
                            @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AppError.class))
                    })
    })
    @Secured("ROLE_USER")
    @PostMapping("/desktop-user")
    public ResponseEntity<UserDtoRes> createNewDesktopUser(@RequestBody @Valid CreateNewDesktopUserReqDto req,
                                                           @AuthenticationPrincipal CustomUserDetails customUserDetails){
        User u = userService.createDeviceUser(customUserDetails.getUser(), req);
        UserDtoRes res = UserDtoRes.mapFromEntity(u);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

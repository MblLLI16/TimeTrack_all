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
import ru.mytimecheck.mainService.models.models.dto.DesktopUserDtoRes;
import ru.mytimecheck.mainService.models.models.dto.UserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.UpdateUserDtoReq;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.UserService;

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
@Tag(name = "User API", description = "")
public class UserController {

    private final UserService userService;
    @Operation(summary = "Изменить профиль")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured("ROLE_ORGANIZATION_ADMIN")
    @PutMapping("/user/{id}")
    public ResponseEntity<UserDtoRes> updateUser(@AuthenticationPrincipal CustomUserDetails customUserDetails,
                                                 @PathVariable UUID id,
                                                 @RequestBody UpdateUserDtoReq req){
        UserDtoRes res = UserDtoRes.mapFromEntity(userService.updateUser(customUserDetails.getUser(), req, id));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
    @Operation(summary = "Получить себя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success")
    })
    @Secured({"ROLE_ORGANIZATION_ADMIN", "ROLE_USER", "ROLE_SYSTEM_ADMIN"})
    @GetMapping("/user/me")
    public ResponseEntity<UserDtoRes> getMe(@AuthenticationPrincipal CustomUserDetails customUserDetails){
        UserDtoRes res = UserDtoRes.mapFromEntity(customUserDetails.getUser());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }
}

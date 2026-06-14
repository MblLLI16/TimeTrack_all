package ru.timetracker.authorizationserver.controllers

;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.timetracker.authorizationserver.exceptions.GeneralException;
import ru.timetracker.authorizationserver.models.entities.User;
import ru.timetracker.authorizationserver.models.enums.UserStatus;
import ru.timetracker.authorizationserver.models.enums.UserType;
import ru.timetracker.authorizationserver.models.models.request.CreateDeviceUserDto;
import ru.timetracker.authorizationserver.models.models.responses.JwtTokenDtoRes;
import ru.timetracker.authorizationserver.models.models.responses.RegisterUserDtoRes;
import ru.timetracker.authorizationserver.models.models.responses.UserDtoRes;
import ru.timetracker.authorizationserver.services.RoleService;
import ru.timetracker.authorizationserver.services.UserService;
import ru.timetracker.authorizationserver.utils.JwtUtil;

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
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "Service method")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Username exists")
    })
    @PostMapping("/service/user")
    public UUID createNewDeviceUser(@RequestBody @Valid CreateDeviceUserDto req){
        if (userService.existByUsername(req.getUsername())) {
            throw new GeneralException(409, "Username exists");
        }
        User user = userService.saveUser(User.builder()
                        .username(req.getUsername())
                        .password(passwordEncoder.encode(req.getPassword()))
                        .status(UserStatus.ACTIVE)
                        .userType(UserType.DESKTOP)
                        .roles(List.of(roleService.getUserRole()))
                .build());
        return user.getId();
    }
    @Operation(summary = "Service method")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Username exists")
    })
    @PostMapping("/service/desktop")
    public ResponseEntity<RegisterUserDtoRes> authById(@RequestParam UUID id){
        if (!userService.existById(id)) {
            throw new GeneralException(409, "Id not exists");
        }
        User user = userService.findById(id);
        JwtTokenDtoRes jwt = JwtTokenDtoRes.builder()
                .access(JwtUtil.generateAccessToken(user))
                .refresh(JwtUtil.generateRefreshToken(user))
                .desktopToken(JwtUtil.generateAccessTokenForDesktop(user))
                .build();
        RegisterUserDtoRes res = RegisterUserDtoRes.builder()
                .user(UserDtoRes.mapFromEntity(user))
                .jwtTokens(jwt)
                .build();
        return ResponseEntity.ok(res);
    }
}

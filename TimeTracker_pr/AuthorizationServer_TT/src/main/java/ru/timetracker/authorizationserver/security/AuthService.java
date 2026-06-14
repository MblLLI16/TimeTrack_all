package ru.timetracker.authorizationserver.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import lombok.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.timetracker.authorizationserver.exceptions.GeneralException;
import ru.timetracker.authorizationserver.exceptions.WrongTokenExc;
import ru.timetracker.authorizationserver.exceptions.auth.BadCredentialsExc;
import ru.timetracker.authorizationserver.feign.MainClient;
import ru.timetracker.authorizationserver.models.entities.User;
import ru.timetracker.authorizationserver.models.enums.AuthFrom;
import ru.timetracker.authorizationserver.models.enums.UserStatus;
import ru.timetracker.authorizationserver.models.enums.UserType;
import ru.timetracker.authorizationserver.models.models.request.*;
import ru.timetracker.authorizationserver.models.models.responses.JwtTokenDtoRes;
import ru.timetracker.authorizationserver.models.models.responses.RegisterUserDtoRes;
import ru.timetracker.authorizationserver.models.models.responses.UserDtoRes;
import ru.timetracker.authorizationserver.services.RoleService;
import ru.timetracker.authorizationserver.services.UserService;
import ru.timetracker.authorizationserver.utils.JwtUtil;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final MainClient mainClient;
    @Transactional
    public RegisterUserDtoRes registerNewUser(RegisterDto req) {
        if (userService.existByUsername(req.getUsername())) {
            throw new GeneralException(409, "Username exists");
        } else if (userService.existByMail(req.getMail())) {
            throw new GeneralException(409, "Mail exists");
        } else {
            User user = userService.saveUser(User.builder()
                    .roles(List.of(roleService.getUserRole()))
                    .mail(req.getMail())
                    .username(req.getUsername())
                    .password(passwordEncoder.encode(req.getPassword()))
                    .status(UserStatus.ACTIVE)
                    .userType(UserType.USER)
                    .build());
            mainClient.registerNewUser(CreateUserDto.builder()
                    .username(req.getUsername())
                    .mail(req.getMail())
                    .userId(user.getId())
                    .name(req.getName())
                    .middleName(req.getMiddleName())
                    .surname(req.getSurname())
                    .build());
            JwtTokenDtoRes jwt = JwtTokenDtoRes.builder()
                    .access(JwtUtil.generateAccessToken(user))
                    .refresh(JwtUtil.generateRefreshToken(user))
                    .build();
            RegisterUserDtoRes res = RegisterUserDtoRes.builder()
                    .user(UserDtoRes.mapFromEntity(user))
                    .jwtTokens(jwt)
                    .build();
            return res;
        }
    }
    public RegisterUserDtoRes login(AuthFrom from, LoginDto req){
        if(!userService.existByUsername(req.getUsername())){
            throw new BadCredentialsExc();
        }
        User user = userService.findByUsername(req.getUsername());
        if(!passwordEncoder.matches(req.getPassword(), user.getPassword())){
            throw new BadCredentialsExc();
        }
        switch (from){
            case DESKTOP -> {
                JwtTokenDtoRes jwt = JwtTokenDtoRes.builder()
                        .access(JwtUtil.generateAccessToken(user))
                        .refresh(JwtUtil.generateRefreshToken(user))
                        .desktopToken(JwtUtil.generateAccessTokenForDesktop(user))
                        .build();
                RegisterUserDtoRes res = RegisterUserDtoRes.builder()
                        .user(UserDtoRes.mapFromEntity(user))
                        .jwtTokens(jwt)
                        .build();
                return res;
            }
            case BROWSER -> {
                JwtTokenDtoRes jwt = JwtTokenDtoRes.builder()
                        .access(JwtUtil.generateAccessToken(user))
                        .refresh(JwtUtil.generateRefreshToken(user))
                        .build();
                RegisterUserDtoRes res = RegisterUserDtoRes.builder()
                        .user(UserDtoRes.mapFromEntity(user))
                        .jwtTokens(jwt)
                        .build();
                return res;
            }
            default -> throw new GeneralException(409, "Для входа десктопа надо передать from");
        }
    }

    public JwtTokenDtoRes refresh(RefreshDto req){
        Jws<Claims> claims = JwtUtil.getClaims(req.getRefresh());
        if(!claims.getBody().get("tokenType").toString().equals("refresh")){
            throw new WrongTokenExc();
        }
        String userId = claims.getBody().get("sub").toString();
        User user = userService.findById(UUID.fromString(userId));
        JwtTokenDtoRes res = JwtTokenDtoRes.builder()
                .access(JwtUtil.generateAccessToken(user))
                .refresh(JwtUtil.generateRefreshToken(user))
                .build();
        return res;
    }
}

package ru.mytimecheck.mainService.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Primary;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.mytimecheck.mainService.models.models.dto.RegisterUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.CreateNewDesktopUserReqDto;

import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@Primary
@FeignClient(name = "auth-server", configuration = FeignConfig.class)
public interface AuthClient {
    @PostMapping("/api/auth/service/user")
    UUID registerNewDesktopUser(CreateNewDesktopUserReqDto req);

    @PostMapping("/api/auth/service/desktop")
    RegisterUserDtoRes authById(@RequestParam UUID id);
}

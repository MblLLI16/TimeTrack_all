package ru.mytimecheck.mainService.feign;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import ru.mytimecheck.mainService.models.models.dto.RegisterUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.CreateNewDesktopUserReqDto;

import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@Component
public class RemoteServiceFallback implements AuthClient {

    private ResponseEntity<?> bad(){
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .build();
    }

    @Override
    public UUID registerNewDesktopUser(CreateNewDesktopUserReqDto req) {
        return null;
    }

    @Override
    public RegisterUserDtoRes authById(UUID id) {
        return null;
    }
}

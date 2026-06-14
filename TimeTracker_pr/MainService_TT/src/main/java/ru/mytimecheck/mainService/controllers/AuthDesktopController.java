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
import ru.mytimecheck.mainService.models.entities.AcceptCode;
import ru.mytimecheck.mainService.models.models.dto.RegisterUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.DesktopSignLinkReq;
import ru.mytimecheck.mainService.models.models.dto.AcceptCodeDtoRes;
import ru.mytimecheck.mainService.security.CustomUserDetails;
import ru.mytimecheck.mainService.services.AcceptCodeService;

@RestController
@RequiredArgsConstructor
@Validated
@CrossOrigin
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("")
@Tag(name = "Auth desktop API", description = "")
public class AuthDesktopController {
    private final AcceptCodeService acceptCodeService;

    @Operation(summary = "Получить код для ссылки на вход десктопа")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "409", description = "Code expired",
                    content = {
                            @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AppError.class))
                    })
    })
    @GetMapping("/desktop/sign-link/validate")
    public ResponseEntity<RegisterUserDtoRes> validateSignLinkForDesktop(@RequestParam String code){
        RegisterUserDtoRes res = acceptCodeService.validateAndSignInDesktop(code);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

    @Operation(summary = "Получить код для ссылки на вход десктопа")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Desktop not found",
                    content = {
                            @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AppError.class))
                    })
    })
    @Secured("ROLE_ORGANIZATION_ADMIN")
    @GetMapping("/desktop/sign-link")
    public ResponseEntity<AcceptCodeDtoRes> getSignLinkForDesktop(@Valid DesktopSignLinkReq req,
                                              @AuthenticationPrincipal CustomUserDetails customUserDetails){
        AcceptCode ac = acceptCodeService.getSignLinkForDesktopUser(req);
        AcceptCodeDtoRes res = new AcceptCodeDtoRes();
        res.setCode(ac.getCode());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(res);
    }

}

package ru.mytimecheck.mainService.models.models.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNewDesktopUserReqDto {
    @NotBlank(message = "Username cant be blank")
    private String username;
    @NotBlank(message = "Password cant be blank")
    private String password;

    private String name;
    private String middleName;
    private String surname;
}

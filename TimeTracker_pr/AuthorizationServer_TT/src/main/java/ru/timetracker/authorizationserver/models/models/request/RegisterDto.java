package ru.timetracker.authorizationserver.models.models.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDto {
    @NotBlank(message = "Mail cant be blank")
    @Email(message = "Wrong mail pattern")
    private String mail;

    @NotBlank(message = "Password cant be blank")
    private String password;

    @NotBlank(message = "username cant be blank")
    private String username;
    private String name;
    private String middleName;
    private String surname;
}

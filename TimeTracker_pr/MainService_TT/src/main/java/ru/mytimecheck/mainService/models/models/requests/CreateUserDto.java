package ru.mytimecheck.mainService.models.models.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDto {
    @NotNull(message = "userId cant be blank")
    private UUID userId;
    private String username;
    private String name;
    private String middleName;
    private String surname;
    @NotBlank(message = "Mail cant be blank")
    @Email(message = "Wrong mail pattern")
    private String mail;
}

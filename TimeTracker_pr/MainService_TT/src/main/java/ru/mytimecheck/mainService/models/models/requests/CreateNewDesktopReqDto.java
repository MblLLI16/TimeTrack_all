package ru.mytimecheck.mainService.models.models.requests;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNewDesktopReqDto {
    private String name;
    @NotNull(message = "userId cant be null")
    private UUID userId;
}

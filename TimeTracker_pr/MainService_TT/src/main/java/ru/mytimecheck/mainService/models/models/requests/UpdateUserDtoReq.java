package ru.mytimecheck.mainService.models.models.requests;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Basic;
import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateUserDtoReq {
    private String name;
    private String middleName;
    private String surname;
    private OffsetDateTime DOB;
}

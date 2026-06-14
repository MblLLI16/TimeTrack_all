package ru.mytimecheck.mainService.models.models.requests;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import ru.mytimecheck.mainService.models.enums.ActivityType;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadDesktopActivityReqDto {
    @NotNull(message = "activityType cant be blank")
    private ActivityType activityType;
    private String title;
    private String appName;
    private String url;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime startTime;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private OffsetDateTime endTime;
}

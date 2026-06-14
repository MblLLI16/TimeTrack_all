package ru.mytimecheck.mainService.models.models.requests;

import lombok.*;

import java.util.UUID;

/**
 * @author Vladimir Krasnov
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DesktopSignLinkReq {
    private UUID userId;
}

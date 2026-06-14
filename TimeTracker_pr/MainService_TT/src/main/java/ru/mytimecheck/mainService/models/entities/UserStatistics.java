package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.mytimecheck.mainService.models.enums.UserFreezeStatus;

import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatistics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    private UserFreezeStatus freezeStatus = UserFreezeStatus.NOT_ACTIVE;
    @Basic
    private OffsetDateTime freezeTill = OffsetDateTime.now();

    private Long durationOfShockMode = 0L;

    @Basic
    private OffsetDateTime lastShockModeCheck = OffsetDateTime.now();

    @Basic
    private OffsetDateTime lastActivity = OffsetDateTime.now();
}

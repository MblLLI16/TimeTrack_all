package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.mytimecheck.mainService.models.enums.ActivityType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DesktopActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @Enumerated(EnumType.STRING)
    private ActivityType activityType;

    private String title;

    @Basic
    private OffsetDateTime startTime;
    @Basic
    private OffsetDateTime endTime;

    private Long duration;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "activity_id")
    private Activity activity;

}

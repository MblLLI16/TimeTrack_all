package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;
import ru.mytimecheck.mainService.models.enums.ActivityType;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    private ActivityType activityType;

    @Enumerated(EnumType.STRING)
    private ActivityCategory activityCategory = ActivityCategory.UNDEFINED;

    @OneToMany(mappedBy = "activity", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH}, orphanRemoval = true)
    private List<DesktopActivity> desktopActivities;

    private String appName;
    private String url;

    @Basic
    private OffsetDateTime time = OffsetDateTime.now();

    private Boolean confirmed = false;
}

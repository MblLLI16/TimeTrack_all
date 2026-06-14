package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import ru.mytimecheck.mainService.models.enums.AchievementType;
import ru.mytimecheck.mainService.models.enums.ActivityCategory;

import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Achievement {
    @Id
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private AchievementType achievementType;

    private Long duration;

    private Integer rewardDiamonds;

    @ElementCollection(targetClass = ActivityCategory.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "activity_categories", joinColumns = @JoinColumn(name = "activity_id"))
    @Column(name = "category")
    private Set<ActivityCategory> categoryList = new HashSet<>();

    @Basic
    private OffsetDateTime createTime = OffsetDateTime.now();

    @OneToMany(mappedBy = "achievement", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH}, orphanRemoval = true)
    private List<AchievementUser> achievementUsers = new ArrayList<>();

}

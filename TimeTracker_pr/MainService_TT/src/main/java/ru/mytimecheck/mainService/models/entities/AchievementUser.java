package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AchievementUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "achievement_id")
    private Achievement achievement;

    private Long userDuration;

    private Long achievementDuration;

    private Boolean received = false;
    private Integer rewardDiamonds;

    @Basic
    private OffsetDateTime time;

    public AchievementUser(User user, Achievement achievement, Long userDuration, Long achievementDuration, Timestamp time) {
        this.user = user;
        this.achievement = achievement;
        this.userDuration = userDuration;
        this.achievementDuration = achievementDuration;
        this.received = false;
        this.rewardDiamonds = null;
        this.time = time != null ? time.toInstant().atOffset(ZoneOffset.UTC) : null;
    }
}

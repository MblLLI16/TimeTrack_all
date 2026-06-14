package ru.mytimecheck.mainService.models.entities

;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;
import ru.mytimecheck.mainService.models.enums.UserType;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(nullable = false, updatable = false, unique = true)
    private UUID authId;
    @Column(unique = true)
    private String mail;
    @Column(unique = true, updatable = false)
    private String username;
    private String name;
    private String middleName;
    private String surname;
    @Basic
    private OffsetDateTime DOB;

    @ElementCollection(targetClass = UserType.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "user_role")
    private Set<UserType> userRoles;

    @Enumerated(EnumType.STRING)
    private UserType userType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @Basic
    private OffsetDateTime createTime = OffsetDateTime.now();

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH}, orphanRemoval = true)
    @JoinColumn(name = "user_inventory_id")
    private UserInventory userInventory = new UserInventory();

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.REFRESH, CascadeType.MERGE}, orphanRemoval = true)
    @JoinColumn(name = "user_statistics_id")
    private UserStatistics userStatistics = new UserStatistics();

    @OneToMany(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH}, orphanRemoval = true)
    private List<AchievementUser> achievements = new ArrayList<>();
}

package ru.mytimecheck.mainService.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AcceptCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    private String code;
    @Basic
    private OffsetDateTime createTime = OffsetDateTime.now();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

}

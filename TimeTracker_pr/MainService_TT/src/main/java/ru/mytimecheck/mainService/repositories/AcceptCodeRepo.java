package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.AcceptCode;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface AcceptCodeRepo extends JpaRepository<AcceptCode, Long> {
    void deleteByCreateTimeBefore(OffsetDateTime cutoffTime);
    Optional<AcceptCode> findByCode(String code);
}

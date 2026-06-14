package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.Activity;

import java.util.Optional;

public interface ActivityRepo extends JpaRepository<Activity, Long> {
    boolean existsByAppName(String appName);
    boolean existsByUrl(String url);
    Optional<Activity> findByAppName(String appName);
    Optional<Activity> findByUrl(String url);

    Page<Activity> findAll(Specification<Activity> spec, Pageable pageable);
}

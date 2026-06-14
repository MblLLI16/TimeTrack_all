package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.Organization;

import java.util.UUID;

public interface OrganizationRepo extends JpaRepository<Organization, UUID> {
}

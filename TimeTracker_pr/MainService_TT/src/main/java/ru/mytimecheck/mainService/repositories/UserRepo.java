package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.enums.UserType;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface UserRepo extends JpaRepository<User, UUID> {
    Optional<User> findByAuthId(UUID authId);
    List<User> findAllByOrganization_idAndUserRolesContainsAndUserRolesNotContains(UUID organization_id, Set<UserType> userTypes, Set<UserType> userTypes2);

    boolean existsByUsername(String username);
}

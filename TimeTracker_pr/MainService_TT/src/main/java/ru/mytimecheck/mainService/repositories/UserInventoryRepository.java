package ru.mytimecheck.mainService.repositories;

import lombok.*;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.mytimecheck.mainService.models.entities.UserInventory;

public interface UserInventoryRepository extends JpaRepository<UserInventory, Long> {
}

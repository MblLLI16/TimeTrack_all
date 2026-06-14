package ru.mytimecheck.mainService.services;

import lombok.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mytimecheck.mainService.models.entities.Organization;
import ru.mytimecheck.mainService.repositories.OrganizationRepo;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final OrganizationRepo organizationRepo;
    @Transactional
    public Organization save(Organization o){
        return organizationRepo.save(o);
    }
}

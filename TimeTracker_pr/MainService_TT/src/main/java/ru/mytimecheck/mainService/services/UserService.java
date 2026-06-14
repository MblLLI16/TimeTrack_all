package ru.mytimecheck.mainService.services;

import jakarta.persistence.EntityManager;
import lombok.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.exceptions.exceptions.UserNotFoundExc;
import ru.mytimecheck.mainService.feign.AuthClient;
import ru.mytimecheck.mainService.models.entities.Organization;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.enums.UserType;
import ru.mytimecheck.mainService.models.models.dto.DesktopUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.CreateNewDesktopUserReqDto;
import ru.mytimecheck.mainService.models.models.requests.CreateUserDto;
import ru.mytimecheck.mainService.models.models.requests.UpdateUserDtoReq;
import ru.mytimecheck.mainService.repositories.UserRepo;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;

/**
 * @author Vladimir Krasnov
 */
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    private final OrganizationService organizationService;
    private final EntityManager entityManager;
    private final AuthClient authClient;
    @Transactional
    public User findByAuthId(UUID id){
        User user = userRepo.findByAuthId(id)
                .orElseThrow(UserNotFoundExc::new);
        return user;
    }
    public User findById(UUID id){
        User user = userRepo.findById(id)
                .orElseThrow(UserNotFoundExc::new);
        return user;
    }

    public User updateUser(User user, UpdateUserDtoReq req, UUID id) {
        if (user.getId().equals(id) || user.getUserType().equals(UserType.ROLE_ORGANIZATION_ADMIN)) {
            User u = findById(id);
            u.setDOB(req.getDOB());
            u.setName(req.getName());
            u.setMiddleName(req.getMiddleName());
            u.setSurname(req.getSurname());
            return userRepo.save(u);
        } else throw  new AccessDeniedException("Access denied");
    }

    public User createNewUser(CreateUserDto req){
        Organization o = new Organization();
        organizationService.save(o);

        User user = new User();
        user.setAuthId(req.getUserId());
        user.setName(req.getName());
        user.setMiddleName(req.getMiddleName());
        user.setSurname(req.getSurname());
        user.setUsername(req.getUsername());
        user.setMail(req.getMail());
        user.setUserRoles(Set.of(UserType.ROLE_ORGANIZATION_ADMIN, UserType.ROLE_USER));
        user.setUserType(UserType.ROLE_ORGANIZATION_ADMIN);
        user.setOrganization(o);
        return userRepo.save(user);
    }

    @Transactional
    public User createDeviceUser(User u, CreateNewDesktopUserReqDto req){
        u = entityManager.merge(u);
        if (userRepo.existsByUsername(req.getUsername())) {
            throw new GeneralException(409, "Username exists");
        }
        User user = new User();
        user.setName(req.getName());
        user.setMiddleName(req.getMiddleName());
        user.setSurname(req.getSurname());
        user.setUsername(req.getUsername());
        user.setUserRoles(Set.of(UserType.ROLE_USER));
        user.setUserType(UserType.ROLE_USER);
        user.setOrganization(u.getOrganization());

        UUID authId = authClient.registerNewDesktopUser(req);
        user.setAuthId(authId);
        userRepo.save(user);
        return user;
    }

    public List<DesktopUserDtoRes> getDesktopUsers(User creator){
        UUID orgId = creator.getOrganization().getId();
        List<User> desktopUsers = userRepo.findAllByOrganization_idAndUserRolesContainsAndUserRolesNotContains(orgId, Set.of(UserType.ROLE_USER), Set.of(UserType.ROLE_ORGANIZATION_ADMIN));
        return desktopUsers.stream().map(DesktopUserDtoRes::mapFromEntity).toList();
    }
}

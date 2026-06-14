package ru.timetracker.authorizationserver.services;

import lombok.*;
import org.springframework.stereotype.Service;
import ru.timetracker.authorizationserver.exceptions.users.UserNotFoundExc;
import ru.timetracker.authorizationserver.models.entities.User;
import ru.timetracker.authorizationserver.repositories.UserRepo;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepo userRepo;

    public User findById(UUID id){
        return userRepo.findById(id)
                .orElseThrow(UserNotFoundExc::new);
    }
    public User findByMail(String mail){
        return userRepo.findByMail(mail)
                .orElseThrow(UserNotFoundExc::new);
    }
    public User findByUsername(String username){
        return userRepo.findByUsername(username)
                .orElseThrow(UserNotFoundExc::new);
    }
    public boolean existByMail(String mail){
        return userRepo.existsByMail(mail);
    }
    public boolean existByUsername(String username){
        return userRepo.existsByUsername(username);
    }
    public boolean existById(UUID id){
        return userRepo.existsById(id);
    }

    public User saveUser(User user){
        return userRepo.save(user);
    }
}

package ru.mytimecheck.mainService.services;

import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.models.entities.Achievement;
import ru.mytimecheck.mainService.models.models.requests.AchievementCreateDtoReq;
import ru.mytimecheck.mainService.repositories.AchievementRepo;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AchievementService {
    private final AchievementRepo achievementRepo;

    public Page<Achievement> getAchievements(Pageable pageable){
        Page<Achievement> res = achievementRepo.findAll(pageable);
        return res;
    }
    public Achievement findById(UUID id){
        Achievement res = achievementRepo.findById(id)
                .orElseThrow(()->new GeneralException(404, "Achievement not found"));
        return res;
    }

    public Achievement createAchievement(AchievementCreateDtoReq req){
        return achievementRepo.save(req.mapToEntity());
    }
}

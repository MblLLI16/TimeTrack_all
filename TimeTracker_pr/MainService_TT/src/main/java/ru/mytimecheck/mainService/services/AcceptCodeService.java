package ru.mytimecheck.mainService.services;

import lombok.*;
import org.springframework.stereotype.Service;
import ru.mytimecheck.mainService.exceptions.GeneralException;
import ru.mytimecheck.mainService.feign.AuthClient;
import ru.mytimecheck.mainService.models.entities.AcceptCode;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.models.dto.RegisterUserDtoRes;
import ru.mytimecheck.mainService.models.models.requests.DesktopSignLinkReq;
import ru.mytimecheck.mainService.repositories.AcceptCodeRepo;
import ru.mytimecheck.mainService.repositories.UserRepo;

import java.security.SecureRandom;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AcceptCodeService {
    private final AcceptCodeRepo acceptCodeRepo;
    private final AuthClient authClient;
    private final UserService userService;

    public static String generateRandomString(int length) {
        // Строка с символами, из которых будет генерироваться случайная строка
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        // Создание объекта Random для генерации случайных чисел
        Random random = new SecureRandom();
        // StringBuilder для построения результата
        StringBuilder sb = new StringBuilder(length);

        // Генерация случайной строки заданной длины
        for (int i = 0; i < length; i++) {
            // Выбор случайного индекса символа из строки characters
            int index = random.nextInt(characters.length());
            // Добавление символа в StringBuilder
            sb.append(characters.charAt(index));
        }

        return sb.toString();
    }

    public AcceptCode getSignLinkForDesktopUser(DesktopSignLinkReq req){
        User u = userService.findById(req.getUserId());
        AcceptCode ac = new AcceptCode();
        ac.setUser(u);
        ac.setCode(generateRandomString(60));
        acceptCodeRepo.save(ac);
        return ac;
    }

    public RegisterUserDtoRes validateAndSignInDesktop(String acceptCode){
        AcceptCode ac = findByCode(acceptCode);
        UUID id = ac.getUser().getAuthId();
        RegisterUserDtoRes res = authClient.authById(id);
        if(res!=null){
            acceptCodeRepo.delete(ac);
        }
        return res;
    }

    public AcceptCode findByCode(String code){
        return acceptCodeRepo.findByCode(code)
                .orElseThrow(()->new GeneralException(409, "Code expired"));
    }
}

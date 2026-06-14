package ru.mytimecheck.mainService.exceptions.exceptions

;

import ru.mytimecheck.mainService.exceptions.GlobalAppException;

public class UserNotFoundExc extends GlobalAppException {
    public UserNotFoundExc() {
        super(404, "User not found");
    }
}

package ru.mytimecheck.mainService.exceptions.exceptions

;

import ru.mytimecheck.mainService.exceptions.GlobalAppException;

public class WrongTokenExc extends GlobalAppException {
    public WrongTokenExc() {
        super(409, "Wrong token");
    }
}

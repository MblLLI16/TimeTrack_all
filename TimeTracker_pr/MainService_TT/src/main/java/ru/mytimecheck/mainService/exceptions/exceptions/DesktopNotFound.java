package ru.mytimecheck.mainService.exceptions.exceptions;

import lombok.*;
import ru.mytimecheck.mainService.exceptions.GlobalAppException;

public class DesktopNotFound extends GlobalAppException {
    public DesktopNotFound() {
        super(404, "Desktop not found");
    }
}

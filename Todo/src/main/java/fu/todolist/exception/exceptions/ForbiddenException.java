package fu.todolist.exception.exceptions;

import fu.todolist.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
    public ForbiddenException(ErrorCode errorCode) {
        super(errorCode.getMessage());
    }
}

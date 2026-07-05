package fu.todolist.exception.exceptions;

import fu.todolist.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class InternalServerException extends RuntimeException {
    public InternalServerException(String message) {
        super(message);
    }
    public InternalServerException(ErrorCode errorCode) {
        super(errorCode.getMessage());
    }
}

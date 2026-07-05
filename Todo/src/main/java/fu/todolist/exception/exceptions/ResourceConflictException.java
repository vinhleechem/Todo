package fu.todolist.exception.exceptions;

import fu.todolist.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class ResourceConflictException extends RuntimeException {
    public ResourceConflictException(String message) {
        super(message);
    }
    public ResourceConflictException(ErrorCode errorCode) {
        super(errorCode.getMessage());
    }
}

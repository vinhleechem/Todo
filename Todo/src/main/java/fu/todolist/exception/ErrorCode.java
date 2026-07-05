package fu.todolist.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    USERNAME_ALREADY_EXISTS("Username đã tồn tại", HttpStatus.BAD_REQUEST),
    INVALID_CREDENTIALS("Sai username hoặc password", HttpStatus.UNAUTHORIZED),
    UNAUTHENTICATED("Bạn chưa đăng nhập", HttpStatus.UNAUTHORIZED),

    USER_NOT_FOUND("Không tìm thấy người dùng", HttpStatus.NOT_FOUND),

    CATEGORY_NOT_FOUND("Không tìm thấy danh mục", HttpStatus.NOT_FOUND),
    CATEGORY_NAME_DUPLICATED("Tên danh mục đã tồn tại", HttpStatus.BAD_REQUEST),

    TASK_NOT_FOUND("Không tìm thấy task", HttpStatus.NOT_FOUND),

    VALIDATION_FAILED("Dữ liệu không hợp lệ", HttpStatus.BAD_REQUEST),

    INTERNAL_SERVER_ERROR("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String message;
    private final HttpStatus status;

    ErrorCode(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }
}

package fu.todolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequest {

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự")
    private String name;

    @Pattern(regexp = "^#([A-Fa-f0-9]{6})$", message = "Mã màu phải đúng định dạng HEX (VD: #FF5733)")
    private String colorCode;
}

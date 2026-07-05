package fu.todolist.service;

import fu.todolist.dto.request.TaskRequest;
import fu.todolist.dto.response.TaskResponse;
import fu.todolist.enums.TaskPriority;
import fu.todolist.enums.TaskStatus;
import fu.todolist.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    PageResponse<TaskResponse> getAll(TaskStatus status, TaskPriority priority, String keyword, Pageable pageable);

    TaskResponse getById(Long id);

    TaskResponse create(TaskRequest request);

    TaskResponse update(Long id, TaskRequest request);

    TaskResponse toggleStatus(Long id);

    void delete(Long id);
}

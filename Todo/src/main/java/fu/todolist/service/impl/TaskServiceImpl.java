package fu.todolist.service.impl;

import fu.todolist.dto.request.TaskRequest;
import fu.todolist.dto.response.TaskResponse;
import fu.todolist.entity.*;
import fu.todolist.enums.TaskPriority;
import fu.todolist.enums.TaskStatus;
import fu.todolist.exception.exceptions.ResourceNotFoundException;
import fu.todolist.exception.ErrorCode;
import fu.todolist.repository.CategoryRepository;
import fu.todolist.repository.TagRepository;
import fu.todolist.repository.TaskAuditLogRepository;
import fu.todolist.repository.TaskRepository;
import fu.todolist.service.TaskService;
import fu.todolist.dto.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final TaskAuditLogRepository auditLogRepository;

    @Override
    public PageResponse<TaskResponse> getAll(TaskStatus status, TaskPriority priority, String keyword, Pageable pageable) {
        Long userId = getCurrentUser().getId();
        String statusStr = status != null ? status.name() : null;
        String priorityStr = priority != null ? priority.name() : null;
        return PageResponse.of(taskRepository.findAllByFilter(userId, statusStr, priorityStr, keyword, pageable)
                .map(TaskResponse::from));
    }

    @Override
    public TaskResponse getById(Long id) {
        return TaskResponse.from(findTaskOfCurrentUser(id));
    }

    @Override
    @Transactional
    public TaskResponse create(TaskRequest request) {
        User currentUser = getCurrentUser();

        Category category = resolveCategory(request.getCategoryId(), currentUser.getId());
        Set<Tag> tags = resolveTags(request.getTags());

        Task task = Task.builder()
                .user(currentUser)
                .category(category)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .tags(tags)
                .build();

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse update(Long id, TaskRequest request) {
        User currentUser = getCurrentUser();
        Task task = findTaskOfCurrentUser(id);

        Category category = resolveCategory(request.getCategoryId(), currentUser.getId());
        Set<Tag> tags = resolveTags(request.getTags());

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority() != null ? request.getPriority() : task.getPriority());
        task.setDueDate(request.getDueDate());
        task.setCategory(category);
        task.setTags(tags);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse toggleStatus(Long id) {
        Task task = findTaskOfCurrentUser(id);
        TaskStatus oldStatus = task.getStatus();
        TaskStatus newStatus = (oldStatus == TaskStatus.PENDING) ? TaskStatus.COMPLETED : TaskStatus.PENDING;

        saveAuditLog(task, oldStatus, newStatus);
        task.setStatus(newStatus);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Task task = findTaskOfCurrentUser(id);
        task.setDeleted(true);
        taskRepository.save(task);
    }

    private Task findTaskOfCurrentUser(Long id) {
        Long userId = getCurrentUser().getId();
        return taskRepository.findByIdAndUserIdAndIsDeletedFalse(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.TASK_NOT_FOUND));
    }

    private Category resolveCategory(Long categoryId, Long userId) {
        if (categoryId == null) return null;
        return categoryRepository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CATEGORY_NOT_FOUND));
    }

    private Set<Tag> resolveTags(Set<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty())
            return new HashSet<>();
        Set<Tag> tags = new HashSet<>();
        for (String name : tagNames) {
            Tag tag = tagRepository.findByName(name.trim())
                    .orElseGet(() -> tagRepository.save(Tag.builder().name(name.trim()).build()));
            tags.add(tag);
        }
        return tags;
    }

    private void saveAuditLog(Task task, TaskStatus oldStatus, TaskStatus newStatus) {
        auditLogRepository.save(TaskAuditLog.builder()
                .task(task)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .build());
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}

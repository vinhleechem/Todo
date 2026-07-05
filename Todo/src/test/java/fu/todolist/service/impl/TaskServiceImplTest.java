package fu.todolist.service.impl;

import fu.todolist.dto.request.TaskRequest;
import fu.todolist.dto.response.PageResponse;
import fu.todolist.dto.response.TaskResponse;
import fu.todolist.entity.*;
import fu.todolist.enums.TaskPriority;
import fu.todolist.enums.TaskStatus;
import fu.todolist.exception.exceptions.ResourceNotFoundException;
import fu.todolist.repository.CategoryRepository;
import fu.todolist.repository.TagRepository;
import fu.todolist.repository.TaskAuditLogRepository;
import fu.todolist.repository.TaskRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private TaskAuditLogRepository auditLogRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private User mockUser;
    private Task mockTask;
    private Category mockCategory;

    @BeforeEach
    void setUp() {
        mockUser = User.builder().id(1L).username("testuser").build();

        mockCategory = Category.builder().id(10L).name("Work").user(mockUser).build();

        mockTask = Task.builder()
                .id(100L)
                .title("Test Task")
                .description("Desc")
                .status(TaskStatus.PENDING)
                .priority(TaskPriority.HIGH)
                .user(mockUser)
                .category(mockCategory)
                .build();

        // Setup Spring Security Context
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = new UsernamePasswordAuthenticationToken(mockUser, null, Collections.emptyList());
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAll_ShouldReturnPageResponse() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> taskPage = new PageImpl<>(List.of(mockTask), pageable, 1);
        
        when(taskRepository.findAllByFilter(eq(1L), any(), any(), any(), eq(pageable)))
                .thenReturn(taskPage);

        // Act
        PageResponse<TaskResponse> response = taskService.getAll(null, null, null, pageable);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals("Test Task", response.getContent().get(0).getTitle());
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
    }

    @Test
    void getById_WhenTaskExists_ShouldReturnTaskResponse() {
        // Arrange
        when(taskRepository.findByIdAndUserIdAndIsDeletedFalse(100L, 1L))
                .thenReturn(Optional.of(mockTask));

        // Act
        TaskResponse response = taskService.getById(100L);

        // Assert
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Test Task", response.getTitle());
    }

    @Test
    void getById_WhenTaskDoesNotExist_ShouldThrowException() {
        // Arrange
        when(taskRepository.findByIdAndUserIdAndIsDeletedFalse(999L, 1L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.getById(999L));
    }

    @Test
    void create_ShouldReturnCreatedTaskResponse() {
        // Arrange
        TaskRequest request = new TaskRequest();
        request.setTitle("New Task");
        request.setCategoryId(10L);
        request.setTags(Set.of("Backend"));

        when(categoryRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(mockCategory));
        when(tagRepository.findByName("Backend")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(i -> {
            Tag t = i.getArgument(0);
            t.setId(1L);
            return t;
        });

        when(taskRepository.save(any(Task.class))).thenAnswer(i -> {
            Task t = i.getArgument(0);
            t.setId(101L);
            return t;
        });

        // Act
        TaskResponse response = taskService.create(request);

        // Assert
        assertNotNull(response);
        assertEquals("New Task", response.getTitle());
        assertEquals("Work", response.getCategoryName());
        assertTrue(response.getTags().contains("Backend"));
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void toggleStatus_ShouldChangeStatusAndSaveAuditLog() {
        // Arrange
        when(taskRepository.findByIdAndUserIdAndIsDeletedFalse(100L, 1L))
                .thenReturn(Optional.of(mockTask)); // currently PENDING

        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        // Act
        TaskResponse response = taskService.toggleStatus(100L);

        // Assert
        assertEquals(TaskStatus.COMPLETED, response.getStatus());
        verify(auditLogRepository, times(1)).save(any(TaskAuditLog.class));
    }

    @Test
    void delete_ShouldSetIsDeletedTrue() {
        // Arrange
        when(taskRepository.findByIdAndUserIdAndIsDeletedFalse(100L, 1L))
                .thenReturn(Optional.of(mockTask));

        // Act
        taskService.delete(100L);

        // Assert
        assertTrue(mockTask.isDeleted());
        verify(taskRepository, times(1)).save(mockTask);
    }
}

package fu.todolist.repository;

import fu.todolist.entity.Task;
import fu.todolist.enums.TaskPriority;
import fu.todolist.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndUserIdAndIsDeletedFalse(Long id, Long userId);

    // Lọc theo status, priority, keyword (search title), có phân trang
    @Query(value = """
            SELECT * FROM tasks t
            WHERE t.user_id = :userId
              AND t.is_deleted = false
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:keyword IS NULL OR LOWER(t.title::text) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """,
            countQuery = """
            SELECT COUNT(*) FROM tasks t
            WHERE t.user_id = :userId
              AND t.is_deleted = false
              AND (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:keyword IS NULL OR LOWER(t.title::text) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """,
            nativeQuery = true)
    Page<Task> findAllByFilter(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("priority") String priority,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}

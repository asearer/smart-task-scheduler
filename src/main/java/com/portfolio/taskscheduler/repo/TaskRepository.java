package com.portfolio.taskscheduler.repo;

import com.portfolio.taskscheduler.model.Task;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Task entity operations.
 *
 * This repository provides both Spring Data JPA generated methods
 * and custom query methods for complex task filtering and retrieval.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    // Basic filtering methods

    /**
     * Find all incomplete tasks ordered by priority (ascending) and due date (ascending).
     * This is the main method used by the scheduler for prioritization.
     */
    List<Task> findByCompletedFalseOrderByPriorityAscDueAtAsc();

    /**
     * Find all completed tasks ordered by completion date (descending).
     */
    List<Task> findByCompletedTrueOrderByCompletedAtDesc();

    /**
     * Find tasks by priority level, excluding completed ones.
     */
    List<Task> findByPriorityAndCompletedFalseOrderByDueAtAsc(int priority);

    /**
     * Find tasks with a specific completion status.
     */
    List<Task> findByCompletedOrderByUpdatedAtDesc(boolean completed);

    // Due date related queries

    /**
     * Find tasks that are due before a specific date and time.
     */
    List<Task> findByDueAtBeforeAndCompletedFalseOrderByDueAtAsc(
        LocalDateTime dateTime
    );

    /**
     * Find tasks that are due between two dates.
     */
    List<Task> findByDueAtBetweenAndCompletedFalseOrderByDueAtAsc(
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    /**
     * Find tasks that have no due date set.
     */
    List<Task> findByDueAtIsNullAndCompletedFalseOrderByPriorityAsc();

    /**
     * Find tasks due within the next specified number of hours.
     */
    @Query(
        "SELECT t FROM Task t WHERE t.completed = false AND t.dueAt IS NOT NULL " +
        "AND t.dueAt <= :deadline ORDER BY t.priority ASC, t.dueAt ASC"
    )
    List<Task> findTasksDueWithinHours(
        @Param("deadline") LocalDateTime deadline
    );

    // Priority based queries

    /**
     * Find high priority tasks (priority 1-2) that are not completed.
     */
    @Query(
        "SELECT t FROM Task t WHERE t.completed = false AND t.priority <= 2 " +
        "ORDER BY t.priority ASC, t.dueAt ASC"
    )
    List<Task> findHighPriorityTasks();

    /**
     * Find tasks with priority greater than specified value.
     */
    List<
        Task
    > findByPriorityGreaterThanAndCompletedFalseOrderByPriorityAscDueAtAsc(
        int priority
    );

    /**
     * Find tasks with priority less than or equal to specified value.
     */
    List<
        Task
    > findByPriorityLessThanEqualAndCompletedFalseOrderByPriorityAscDueAtAsc(
        int priority
    );

    // Text search queries

    /**
     * Find tasks by title containing the specified text (case-insensitive).
     */
    List<Task> findByTitleContainingIgnoreCaseOrderByUpdatedAtDesc(
        String title
    );

    /**
     * Find tasks by description containing the specified text (case-insensitive).
     */
    List<Task> findByDescriptionContainingIgnoreCaseOrderByUpdatedAtDesc(
        String description
    );

    /**
     * Find tasks by title or description containing the specified text.
     */
    @Query(
        "SELECT t FROM Task t WHERE " +
        "LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
        "LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
        "ORDER BY t.updatedAt DESC"
    )
    List<Task> findByTitleOrDescriptionContaining(
        @Param("searchTerm") String searchTerm
    );

    // Statistical queries

    /**
     * Count tasks by completion status.
     */
    long countByCompleted(boolean completed);

    /**
     * Count tasks by priority level.
     */
    long countByPriorityAndCompletedFalse(int priority);

    /**
     * Count overdue tasks (past due date and not completed).
     */
    @Query(
        "SELECT COUNT(t) FROM Task t WHERE t.completed = false " +
        "AND t.dueAt IS NOT NULL AND t.dueAt < :currentTime"
    )
    long countOverdueTasks(@Param("currentTime") LocalDateTime currentTime);

    /**
     * Count tasks due within specified hours.
     */
    @Query(
        "SELECT COUNT(t) FROM Task t WHERE t.completed = false " +
        "AND t.dueAt IS NOT NULL AND t.dueAt <= :deadline"
    )
    long countTasksDueWithinHours(@Param("deadline") LocalDateTime deadline);

    // Date range queries

    /**
     * Find tasks created within a date range.
     */
    List<Task> findByCreatedAtBetweenOrderByCreatedAtDesc(
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    /**
     * Find tasks completed within a date range.
     */
    List<Task> findByCompletedAtBetweenOrderByCompletedAtDesc(
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    /**
     * Find tasks updated within a date range.
     */
    List<Task> findByUpdatedAtBetweenOrderByUpdatedAtDesc(
        LocalDateTime startDate,
        LocalDateTime endDate
    );

    // Complex queries

    /**
     * Find the next task to work on (highest priority, earliest due date).
     */
    @Query(
        "SELECT t FROM Task t WHERE t.completed = false " +
        "ORDER BY t.priority ASC, " +
        "CASE WHEN t.dueAt IS NULL THEN 1 ELSE 0 END ASC, " +
        "t.dueAt ASC"
    )
    Optional<Task> findNextTaskToWorkOn();

    /**
     * Find tasks that need attention (high priority or overdue).
     */
    @Query(
        "SELECT t FROM Task t WHERE t.completed = false AND (" +
        "t.priority <= 2 OR " +
        "(t.dueAt IS NOT NULL AND t.dueAt < :currentTime)" +
        ") ORDER BY t.priority ASC, t.dueAt ASC"
    )
    List<Task> findTasksNeedingAttention(
        @Param("currentTime") LocalDateTime currentTime
    );

    /**
     * Find recently updated tasks (within last N days).
     */
    @Query(
        "SELECT t FROM Task t WHERE t.updatedAt >= :sinceDate " +
        "ORDER BY t.updatedAt DESC"
    )
    List<Task> findRecentlyUpdatedTasks(
        @Param("sinceDate") LocalDateTime sinceDate
    );

    /**
     * Find tasks by multiple criteria with flexible ordering.
     */
    @Query(
        "SELECT t FROM Task t WHERE " +
        "(:completed IS NULL OR t.completed = :completed) AND " +
        "(:priority IS NULL OR t.priority = :priority) AND " +
        "(:overdue = false OR (t.dueAt IS NOT NULL AND t.dueAt < :currentTime)) " +
        "ORDER BY t.priority ASC, t.dueAt ASC NULLS LAST"
    )
    List<Task> findTasksByCriteria(
        @Param("completed") Boolean completed,
        @Param("priority") Integer priority,
        @Param("overdue") boolean overdue,
        @Param("currentTime") LocalDateTime currentTime
    );

    // Batch operations support

    /**
     * Find tasks that were created more than specified days ago.
     */
    @Query("SELECT t FROM Task t WHERE t.createdAt < :cutoffDate")
    List<Task> findTasksCreatedBefore(
        @Param("cutoffDate") LocalDateTime cutoffDate
    );

    /**
     * Check if a task with the same title exists (for duplicate detection).
     */
    boolean existsByTitleIgnoreCase(String title);

    /**
     * Find the most recently created task by a user (if user tracking is added later).
     */
    @Query("SELECT t FROM Task t ORDER BY t.createdAt DESC")
    List<Task> findRecentTasks();
}

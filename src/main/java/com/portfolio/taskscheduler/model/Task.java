package com.portfolio.taskscheduler.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Task entity representing a task in the smart task scheduler system.
 *
 * Each task has a title, optional description, due date, priority level,
 * and completion status. The system automatically tracks creation and
 * modification timestamps.
 */
@Entity
@Table(
    name = "tasks",
    indexes = {
        @Index(
            name = "idx_task_completed_priority_due",
            columnList = "completed, priority, dueAt"
        ),
        @Index(name = "idx_task_due_date", columnList = "dueAt"),
        @Index(name = "idx_task_priority", columnList = "priority"),
    }
)
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Task title is required")
    @Size(
        min = 1,
        max = 255,
        message = "Task title must be between 1 and 255 characters"
    )
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Size(
        max = 2000,
        message = "Task description must be 2000 characters or less"
    )
    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "due_at")
    private LocalDateTime dueAt;

    @Min(value = 1, message = "Priority must be between 1 (high) and 5 (low)")
    @Max(value = 5, message = "Priority must be between 1 (high) and 5 (low)")
    @Column(name = "priority", nullable = false)
    private int priority = 3; // Default to medium priority

    @Column(name = "completed", nullable = false)
    private boolean completed = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    // Default constructor
    public Task() {}

    // Constructor with required fields
    public Task(String title) {
        this.title = title;
    }

    // Constructor with main fields
    public Task(
        String title,
        String description,
        LocalDateTime dueAt,
        int priority
    ) {
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.priority = priority;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        // Automatically set completion timestamp
        if (completed && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        } else if (!completed) {
            this.completedAt = null;
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    // Utility methods

    /**
     * Checks if the task is overdue (past due date and not completed).
     */
    public boolean isOverdue() {
        return (
            !completed && dueAt != null && dueAt.isBefore(LocalDateTime.now())
        );
    }

    /**
     * Gets the priority description.
     */
    public String getPriorityDescription() {
        return switch (priority) {
            case 1 -> "High";
            case 2 -> "Medium-High";
            case 3 -> "Medium";
            case 4 -> "Medium-Low";
            case 5 -> "Low";
            default -> "Unknown";
        };
    }

    /**
     * Checks if the task is due within the specified hours.
     */
    public boolean isDueWithin(long hours) {
        if (dueAt == null) {
            return false;
        }
        return dueAt.isBefore(LocalDateTime.now().plusHours(hours));
    }

    /**
     * Marks the task as completed and sets the completion timestamp.
     */
    public void markAsCompleted() {
        this.completed = true;
        this.completedAt = LocalDateTime.now();
    }

    /**
     * Marks the task as incomplete and clears the completion timestamp.
     */
    public void markAsIncomplete() {
        this.completed = false;
        this.completedAt = null;
    }

    // JPA lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();

        // Auto-set completion timestamp
        if (completed && completedAt == null) {
            completedAt = LocalDateTime.now();
        } else if (!completed && completedAt != null) {
            completedAt = null;
        }
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // toString
    @Override
    public String toString() {
        return (
            "Task{" +
            "id=" +
            id +
            ", title='" +
            title +
            '\'' +
            ", description='" +
            description +
            '\'' +
            ", dueAt=" +
            dueAt +
            ", priority=" +
            priority +
            ", completed=" +
            completed +
            ", createdAt=" +
            createdAt +
            ", updatedAt=" +
            updatedAt +
            ", completedAt=" +
            completedAt +
            '}'
        );
    }
}

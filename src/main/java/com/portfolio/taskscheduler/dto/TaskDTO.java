package com.portfolio.taskscheduler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Task data transfer object")
public class TaskDTO {

    @Schema(description = "Unique identifier of the task", example = "1")
    private Long id;

    @Schema(description = "Title of the task", example = "Complete project documentation", required = true)
    private String title;

    @Schema(description = "Detailed description of the task", example = "Write comprehensive documentation for the task scheduler project")
    private String description;

    @Schema(description = "Due date and time for the task", example = "2024-12-31T23:59:59")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dueAt;

    @Schema(description = "Priority level of the task (1=high, 2=medium-high, 3=medium, 4=medium-low, 5=low)",
            example = "3", minimum = "1", maximum = "5")
    private int priority;

    @Schema(description = "Whether the task is completed", example = "false")
    private boolean completed;

    // Default constructor
    public TaskDTO() {}

    // Constructor with all fields
    public TaskDTO(Long id, String title, String description, LocalDateTime dueAt, int priority, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueAt = dueAt;
        this.priority = priority;
        this.completed = completed;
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
    }

    @Override
    public String toString() {
        return "TaskDTO{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", dueAt=" + dueAt +
                ", priority=" + priority +
                ", completed=" + completed +
                '}';
    }
}

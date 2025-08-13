package com.portfolio.taskscheduler.service;

import com.portfolio.taskscheduler.model.Task;
import com.portfolio.taskscheduler.repo.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public List<Task> getPendingTasks() {
        return taskRepository.findByCompletedFalseOrderByPriorityAscDueAtAsc();
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Task createTask(Task task) {
        validateTask(task);

        // Set default values
        if (task.getPriority() == 0) {
            task.setPriority(3); // Default to medium priority
        }
        if (task.isCompleted() && task.getDueAt() == null) {
            task.setCompleted(false); // Can't be completed without due date initially
        }

        return taskRepository.save(task);
    }

    public Task updateTask(Long id, Task taskUpdate) {
        return taskRepository.findById(id)
            .map(existingTask -> {
                validateTask(taskUpdate);

                existingTask.setTitle(taskUpdate.getTitle());
                existingTask.setDescription(taskUpdate.getDescription());
                existingTask.setDueAt(taskUpdate.getDueAt());
                existingTask.setPriority(taskUpdate.getPriority());
                existingTask.setCompleted(taskUpdate.isCompleted());

                return taskRepository.save(existingTask);
            })
            .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    public Task markTaskComplete(Long id) {
        return taskRepository.findById(id)
            .map(task -> {
                task.setCompleted(true);
                return taskRepository.save(task);
            })
            .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
    }

    public Task markTaskIncomplete(Long id) {
        return taskRepository.findById(id)
            .map(task -> {
                task.setCompleted(false);
                return taskRepository.save(task);
            })
            .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));
    }

    public List<Task> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        return taskRepository.findByCompletedFalseOrderByPriorityAscDueAtAsc()
            .stream()
            .filter(task -> task.getDueAt() != null && task.getDueAt().isBefore(now))
            .toList();
    }

    public List<Task> getTasksByPriority(int priority) {
        return taskRepository.findByCompletedFalseOrderByPriorityAscDueAtAsc()
            .stream()
            .filter(task -> task.getPriority() == priority)
            .toList();
    }

    private void validateTask(Task task) {
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new TaskValidationException("Task title is required");
        }

        if (task.getTitle().length() > 255) {
            throw new TaskValidationException("Task title must be 255 characters or less");
        }

        if (task.getDescription() != null && task.getDescription().length() > 2000) {
            throw new TaskValidationException("Task description must be 2000 characters or less");
        }

        if (task.getPriority() < 1 || task.getPriority() > 5) {
            throw new TaskValidationException("Task priority must be between 1 (high) and 5 (low)");
        }

        if (task.getDueAt() != null && task.getDueAt().isBefore(LocalDateTime.now().minusDays(1))) {
            throw new TaskValidationException("Task due date cannot be more than 1 day in the past");
        }
    }

    // Custom exceptions
    public static class TaskNotFoundException extends RuntimeException {
        public TaskNotFoundException(String message) {
            super(message);
        }
    }

    public static class TaskValidationException extends RuntimeException {
        public TaskValidationException(String message) {
            super(message);
        }
    }
}

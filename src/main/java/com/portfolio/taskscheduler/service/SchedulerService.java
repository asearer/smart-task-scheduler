package com.portfolio.taskscheduler.service;

import com.portfolio.taskscheduler.model.Task;
import com.portfolio.taskscheduler.repo.TaskRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(
        SchedulerService.class
    );

    private final TaskRepository taskRepository;

    @Value("${task.scheduler.reprioritize.enabled:true}")
    private boolean reprioritizeEnabled;

    @Value("${task.scheduler.reprioritize.interval:60000}")
    private long reprioritizeInterval;

    public SchedulerService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Automatically reprioritizes tasks based on their due dates.
     * Runs at a configurable interval (default: every minute for demo purposes).
     * In production, this should be tuned to run less frequently (e.g., every hour).
     */
    @Scheduled(
        fixedRateString = "${task.scheduler.reprioritize.interval:60000}"
    )
    @Transactional
    public void reprioritizeTasks() {
        if (!reprioritizeEnabled) {
            logger.debug("Task reprioritization is disabled");
            return;
        }

        logger.info("Starting automatic task reprioritization");

        try {
            List<Task> incompleteTasks =
                taskRepository.findByCompletedFalseOrderByPriorityAscDueAtAsc();

            if (incompleteTasks.isEmpty()) {
                logger.info("No incomplete tasks found for reprioritization");
                return;
            }

            LocalDateTime now = LocalDateTime.now();
            int updatedTasksCount = 0;

            for (Task task : incompleteTasks) {
                if (task.getDueAt() == null) {
                    // Tasks without due dates keep their current priority
                    continue;
                }

                int originalPriority = task.getPriority();
                int newPriority = calculatePriority(task.getDueAt(), now);

                if (originalPriority != newPriority) {
                    task.setPriority(newPriority);
                    updatedTasksCount++;

                    logger.debug(
                        "Task '{}' (ID: {}) priority changed from {} to {} based on due date: {}",
                        task.getTitle(),
                        task.getId(),
                        originalPriority,
                        newPriority,
                        task.getDueAt()
                    );
                }
            }

            if (updatedTasksCount > 0) {
                taskRepository.saveAll(incompleteTasks);
                logger.info(
                    "Reprioritization completed. Updated {} tasks out of {} incomplete tasks",
                    updatedTasksCount,
                    incompleteTasks.size()
                );
            } else {
                logger.info(
                    "Reprioritization completed. No priority changes needed for {} incomplete tasks",
                    incompleteTasks.size()
                );
            }
        } catch (Exception e) {
            logger.error("Error occurred during task reprioritization", e);
        }
    }

    /**
     * Calculates priority based on the time remaining until due date.
     * Priority levels:
     * 1 = High priority (due within 24 hours or overdue)
     * 2 = Medium-high priority (due within 72 hours)
     * 3 = Medium priority (due within 1 week)
     * 4 = Medium-low priority (due within 2 weeks)
     * 5 = Low priority (due after 2 weeks)
     */
    private int calculatePriority(LocalDateTime dueDate, LocalDateTime now) {
        Duration timeUntilDue = Duration.between(now, dueDate);
        long hoursUntilDue = timeUntilDue.toHours();

        if (hoursUntilDue <= 24) {
            return 1; // High priority - due within 24 hours or overdue
        } else if (hoursUntilDue <= 72) {
            return 2; // Medium-high priority - due within 3 days
        } else if (hoursUntilDue <= 168) {
            // 7 days * 24 hours
            return 3; // Medium priority - due within 1 week
        } else if (hoursUntilDue <= 336) {
            // 14 days * 24 hours
            return 4; // Medium-low priority - due within 2 weeks
        } else {
            return 5; // Low priority - due after 2 weeks
        }
    }

    /**
     * Gets statistics about the current task reprioritization status.
     */
    public TaskStatistics getTaskStatistics() {
        logger.debug("Generating task statistics");

        List<Task> allTasks = taskRepository.findAll();
        List<Task> incompleteTasks =
            taskRepository.findByCompletedFalseOrderByPriorityAscDueAtAsc();

        LocalDateTime now = LocalDateTime.now();

        long overdueTasks = incompleteTasks
            .stream()
            .filter(
                task -> task.getDueAt() != null && task.getDueAt().isBefore(now)
            )
            .count();

        long highPriorityTasks = incompleteTasks
            .stream()
            .filter(task -> task.getPriority() == 1)
            .count();

        long completedTasks = allTasks.size() - incompleteTasks.size();

        TaskStatistics stats = new TaskStatistics(
            allTasks.size(),
            completedTasks,
            incompleteTasks.size(),
            overdueTasks,
            highPriorityTasks,
            reprioritizeEnabled
        );

        logger.debug("Task statistics generated: {}", stats);
        return stats;
    }

    /**
     * Manually triggers task reprioritization.
     * Useful for testing or administrative purposes.
     */
    public void triggerManualReprioritization() {
        logger.info("Manual task reprioritization triggered");
        reprioritizeTasks();
    }

    /**
     * Enables or disables automatic task reprioritization.
     */
    public void setReprioritizationEnabled(boolean enabled) {
        this.reprioritizeEnabled = enabled;
        logger.info(
            "Task reprioritization {}",
            enabled ? "enabled" : "disabled"
        );
    }

    /**
     * Data class for task statistics.
     */
    public static class TaskStatistics {

        private final long totalTasks;
        private final long completedTasks;
        private final long incompleteTasks;
        private final long overdueTasks;
        private final long highPriorityTasks;
        private final boolean reprioritizationEnabled;

        public TaskStatistics(
            long totalTasks,
            long completedTasks,
            long incompleteTasks,
            long overdueTasks,
            long highPriorityTasks,
            boolean reprioritizationEnabled
        ) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.incompleteTasks = incompleteTasks;
            this.overdueTasks = overdueTasks;
            this.highPriorityTasks = highPriorityTasks;
            this.reprioritizationEnabled = reprioritizationEnabled;
        }

        public long getTotalTasks() {
            return totalTasks;
        }

        public long getCompletedTasks() {
            return completedTasks;
        }

        public long getIncompleteTasks() {
            return incompleteTasks;
        }

        public long getOverdueTasks() {
            return overdueTasks;
        }

        public long getHighPriorityTasks() {
            return highPriorityTasks;
        }

        public boolean isReprioritizationEnabled() {
            return reprioritizationEnabled;
        }

        @Override
        public String toString() {
            return (
                "TaskStatistics{" +
                "totalTasks=" +
                totalTasks +
                ", completedTasks=" +
                completedTasks +
                ", incompleteTasks=" +
                incompleteTasks +
                ", overdueTasks=" +
                overdueTasks +
                ", highPriorityTasks=" +
                highPriorityTasks +
                ", reprioritizationEnabled=" +
                reprioritizationEnabled +
                '}'
            );
        }
    }
}

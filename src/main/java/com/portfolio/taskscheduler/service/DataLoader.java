package com.portfolio.taskscheduler.service;

import com.portfolio.taskscheduler.model.Task;
import com.portfolio.taskscheduler.repo.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DataLoader service that initializes the database with sample tasks
 * when the application starts (if no tasks exist).
 *
 * This component implements CommandLineRunner to execute initialization
 * logic after the Spring Boot application context is loaded.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final TaskRepository taskRepository;

    public DataLoader(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (shouldLoadSampleData()) {
            logger.info("Loading sample task data...");
            loadSampleTasks();
            logger.info("Sample task data loaded successfully");
        } else {
            logger.info("Database already contains tasks, skipping sample data loading");
        }
    }

    private boolean shouldLoadSampleData() {
        return taskRepository.count() == 0;
    }

    private void loadSampleTasks() {
        LocalDateTime now = LocalDateTime.now();

        List<Task> sampleTasks = List.of(
            // High priority tasks (due soon)
            createTask(
                "Complete quarterly report",
                "Prepare and finalize the Q4 financial report for stakeholders. Include all department metrics and forecasts.",
                now.plusHours(6),
                1
            ),
            createTask(
                "Fix critical bug in production",
                "Address the authentication timeout issue that's affecting users. Priority: Critical",
                now.plusHours(12),
                1
            ),

            // Medium-high priority tasks
            createTask(
                "Review pull requests",
                "Review and approve pending pull requests from the development team. Focus on security and performance.",
                now.plusDays(2),
                2
            ),
            createTask(
                "Prepare presentation for board meeting",
                "Create slides for the upcoming board meeting. Include project status, budget updates, and future roadmap.",
                now.plusDays(3),
                2
            ),

            // Medium priority tasks
            createTask(
                "Update project documentation",
                "Review and update all project documentation to reflect recent changes and new features.",
                now.plusWeeks(1),
                3
            ),
            createTask(
                "Conduct team performance reviews",
                "Schedule and conduct quarterly performance reviews with all team members.",
                now.plusDays(8),
                3
            ),
            createTask(
                "Plan next sprint backlog",
                "Meet with product owner to prioritize and plan tasks for the next development sprint.",
                now.plusDays(6),
                3
            ),

            // Medium-low priority tasks
            createTask(
                "Optimize database queries",
                "Review and optimize slow database queries to improve application performance.",
                now.plusWeeks(2),
                4
            ),
            createTask(
                "Update dependencies",
                "Check for and update outdated dependencies in all projects. Ensure compatibility and security.",
                now.plusDays(10),
                4
            ),

            // Low priority tasks
            createTask(
                "Research new development tools",
                "Investigate new development tools and frameworks that could improve team productivity.",
                now.plusWeeks(4),
                5
            ),
            createTask(
                "Organize team building event",
                "Plan and organize a team building activity for the development team.",
                now.plusWeeks(3),
                5
            ),

            // Overdue tasks (for demonstration)
            createTask(
                "Complete training certification",
                "Finish the required cybersecurity training and obtain certification.",
                now.minusDays(2),
                2
            ),

            // Completed tasks (for demonstration)
            createCompletedTask(
                "Setup development environment",
                "Configure local development environment with all necessary tools and dependencies.",
                now.minusDays(5),
                3
            ),
            createCompletedTask(
                "Write unit tests for user service",
                "Create comprehensive unit tests for the user authentication service.",
                now.minusDays(3),
                2
            ),

            // Tasks without due dates
            createTask(
                "Refactor legacy code",
                "Identify and refactor legacy code modules to improve maintainability.",
                null,
                4
            ),
            createTask(
                "Create coding standards document",
                "Develop a comprehensive coding standards document for the team.",
                null,
                5
            )
        );

        try {
            taskRepository.saveAll(sampleTasks);
            logger.info("Saved {} sample tasks to database", sampleTasks.size());
        } catch (Exception e) {
            logger.error("Failed to save sample tasks", e);
        }
    }

    private Task createTask(String title, String description, LocalDateTime dueAt, int priority) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setDueAt(dueAt);
        task.setPriority(priority);
        task.setCompleted(false);
        return task;
    }

    private Task createCompletedTask(String title, String description, LocalDateTime dueAt, int priority) {
        Task task = createTask(title, description, dueAt, priority);
        task.setCompleted(true);
        task.setCompletedAt(LocalDateTime.now().minusDays(1));
        return task;
    }
}

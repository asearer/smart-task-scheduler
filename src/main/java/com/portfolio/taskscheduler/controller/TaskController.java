package com.portfolio.taskscheduler.controller;

import com.portfolio.taskscheduler.dto.CreateTaskRequest;
import com.portfolio.taskscheduler.dto.TaskDTO;
import com.portfolio.taskscheduler.mapper.TaskMapper;
import com.portfolio.taskscheduler.model.Task;
import com.portfolio.taskscheduler.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@Tag(
    name = "Task Management",
    description = "APIs for managing tasks in the smart task scheduler"
)
@CrossOrigin(origins = "*", maxAge = 3600)
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    @Operation(
        summary = "Get all tasks",
        description = "Retrieve a list of all tasks in the system"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved tasks",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
        }
    )
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        List<TaskDTO> taskDTOs = taskMapper.toDTOList(tasks);
        return ResponseEntity.ok(taskDTOs);
    }

    @Operation(
        summary = "Get pending tasks",
        description = "Retrieve all incomplete tasks ordered by priority and due date"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved pending tasks",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
        }
    )
    @GetMapping("/pending")
    public ResponseEntity<List<TaskDTO>> getPendingTasks() {
        List<Task> tasks = taskService.getPendingTasks();
        List<TaskDTO> taskDTOs = taskMapper.toDTOList(tasks);
        return ResponseEntity.ok(taskDTOs);
    }

    @Operation(
        summary = "Get overdue tasks",
        description = "Retrieve all tasks that are past their due date and not completed"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved overdue tasks",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
        }
    )
    @GetMapping("/overdue")
    public ResponseEntity<List<TaskDTO>> getOverdueTasks() {
        List<Task> tasks = taskService.getOverdueTasks();
        List<TaskDTO> taskDTOs = taskMapper.toDTOList(tasks);
        return ResponseEntity.ok(taskDTOs);
    }

    @Operation(
        summary = "Get tasks by priority",
        description = "Retrieve all incomplete tasks with a specific priority level"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved tasks by priority",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid priority value"
            ),
        }
    )
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskDTO>> getTasksByPriority(
        @Parameter(
            description = "Priority level (1=high, 2=medium-high, 3=medium, 4=medium-low, 5=low)"
        ) @PathVariable int priority
    ) {
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException(
                "Priority must be between 1 and 5"
            );
        }

        List<Task> tasks = taskService.getTasksByPriority(priority);
        List<TaskDTO> taskDTOs = taskMapper.toDTOList(tasks);
        return ResponseEntity.ok(taskDTOs);
    }

    @Operation(
        summary = "Get task by ID",
        description = "Retrieve a specific task by its unique identifier"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Task found",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(responseCode = "404", description = "Task not found"),
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> getTaskById(
        @Parameter(
            description = "ID of the task to retrieve"
        ) @PathVariable Long id
    ) {
        Task task = taskService
            .getTaskById(id)
            .orElseThrow(() ->
                new TaskService.TaskNotFoundException(
                    "Task not found with id: " + id
                )
            );

        TaskDTO taskDTO = taskMapper.toDTO(task);
        return ResponseEntity.ok(taskDTO);
    }

    @Operation(
        summary = "Create a new task",
        description = "Create a new task with the provided details"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "201",
                description = "Task created successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid task data provided"
            ),
        }
    )
    @PostMapping
    public ResponseEntity<TaskDTO> createTask(
        @Parameter(
            description = "Task details for creation"
        ) @RequestBody CreateTaskRequest createRequest
    ) {
        Task task = taskMapper.toEntity(createRequest);
        Task savedTask = taskService.createTask(task);
        TaskDTO taskDTO = taskMapper.toDTO(savedTask);

        return ResponseEntity.status(HttpStatus.CREATED).body(taskDTO);
    }

    @Operation(
        summary = "Update a task",
        description = "Update an existing task with new details"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Task updated successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(responseCode = "404", description = "Task not found"),
            @ApiResponse(
                responseCode = "400",
                description = "Invalid task data provided"
            ),
        }
    )
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(
        @Parameter(
            description = "ID of the task to update"
        ) @PathVariable Long id,
        @Parameter(
            description = "Updated task details"
        ) @RequestBody TaskDTO taskDTO
    ) {
        Task task = taskMapper.toEntity(taskDTO);
        Task updatedTask = taskService.updateTask(id, task);
        TaskDTO updatedTaskDTO = taskMapper.toDTO(updatedTask);

        return ResponseEntity.ok(updatedTaskDTO);
    }

    @Operation(
        summary = "Mark task as complete",
        description = "Mark a specific task as completed"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Task marked as complete",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(responseCode = "404", description = "Task not found"),
        }
    )
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TaskDTO> markTaskComplete(
        @Parameter(
            description = "ID of the task to complete"
        ) @PathVariable Long id
    ) {
        Task completedTask = taskService.markTaskComplete(id);
        TaskDTO taskDTO = taskMapper.toDTO(completedTask);

        return ResponseEntity.ok(taskDTO);
    }

    @Operation(
        summary = "Mark task as incomplete",
        description = "Mark a specific task as incomplete"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Task marked as incomplete",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TaskDTO.class)
                )
            ),
            @ApiResponse(responseCode = "404", description = "Task not found"),
        }
    )
    @PatchMapping("/{id}/incomplete")
    public ResponseEntity<TaskDTO> markTaskIncomplete(
        @Parameter(
            description = "ID of the task to mark incomplete"
        ) @PathVariable Long id
    ) {
        Task incompleteTask = taskService.markTaskIncomplete(id);
        TaskDTO taskDTO = taskMapper.toDTO(incompleteTask);

        return ResponseEntity.ok(taskDTO);
    }

    @Operation(
        summary = "Delete a task",
        description = "Delete a specific task from the system"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "204",
                description = "Task deleted successfully"
            ),
            @ApiResponse(responseCode = "404", description = "Task not found"),
        }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
        @Parameter(
            description = "ID of the task to delete"
        ) @PathVariable Long id
    ) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}

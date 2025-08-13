package com.portfolio.taskscheduler.controller;

import com.portfolio.taskscheduler.service.SchedulerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(
    name = "Admin Management",
    description = "Administrative APIs for managing the task scheduler system"
)
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {

    private final SchedulerService schedulerService;

    public AdminController(SchedulerService schedulerService) {
        this.schedulerService = schedulerService;
    }

    @Operation(
        summary = "Get task statistics",
        description = "Retrieve comprehensive statistics about tasks in the system"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved task statistics",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = SchedulerService.TaskStatistics.class)
                )
            ),
        }
    )
    @GetMapping("/statistics")
    public ResponseEntity<SchedulerService.TaskStatistics> getTaskStatistics() {
        SchedulerService.TaskStatistics stats = schedulerService.getTaskStatistics();
        return ResponseEntity.ok(stats);
    }

    @Operation(
        summary = "Trigger manual reprioritization",
        description = "Manually trigger the task reprioritization process"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Reprioritization triggered successfully"
            ),
        }
    )
    @PostMapping("/reprioritize")
    public ResponseEntity<Map<String, String>> triggerReprioritization() {
        schedulerService.triggerManualReprioritization();

        Map<String, String> response = new HashMap<>();
        response.put("message", "Task reprioritization triggered successfully");
        response.put("status", "completed");

        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Enable/Disable automatic reprioritization",
        description = "Enable or disable the automatic task reprioritization feature"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Reprioritization setting updated successfully"
            ),
        }
    )
    @PatchMapping("/reprioritization/{enabled}")
    public ResponseEntity<Map<String, Object>> setReprioritizationEnabled(
        @Parameter(
            description = "Whether to enable (true) or disable (false) automatic reprioritization"
        ) @PathVariable boolean enabled
    ) {
        schedulerService.setReprioritizationEnabled(enabled);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Automatic reprioritization " + (enabled ? "enabled" : "disabled"));
        response.put("reprioritizationEnabled", enabled);

        return ResponseEntity.ok(response);
    }

    @Operation(
        summary = "Get system health",
        description = "Get basic health information about the task scheduler system"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "System health information retrieved successfully"
            ),
        }
    )
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        SchedulerService.TaskStatistics stats = schedulerService.getTaskStatistics();

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", java.time.LocalDateTime.now());
        health.put("taskStatistics", stats);

        Map<String, Object> scheduler = new HashMap<>();
        scheduler.put("reprioritizationEnabled", stats.isReprioritizationEnabled());
        scheduler.put("status", stats.isReprioritizationEnabled() ? "ACTIVE" : "DISABLED");

        health.put("scheduler", scheduler);

        return ResponseEntity.ok(health);
    }

    @Operation(
        summary = "Get scheduler configuration",
        description = "Retrieve current scheduler configuration settings"
    )
    @ApiResponses(
        value = {
            @ApiResponse(
                responseCode = "200",
                description = "Scheduler configuration retrieved successfully"
            ),
        }
    )
    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getSchedulerConfig() {
        SchedulerService.TaskStatistics stats = schedulerService.getTaskStatistics();

        Map<String, Object> config = new HashMap<>();
        config.put("reprioritizationEnabled", stats.isReprioritizationEnabled());
        config.put("priorityLevels", Map.of(
            "1", "High priority (due within 24 hours or overdue)",
            "2", "Medium-high priority (due within 72 hours)",
            "3", "Medium priority (due within 1 week)",
            "4", "Medium-low priority (due within 2 weeks)",
            "5", "Low priority (due after 2 weeks)"
        ));
        config.put("schedulerDescription", "Automatic task reprioritization based on due dates");

        return ResponseEntity.ok(config);
    }
}

package com.portfolio.taskscheduler.mapper;

import com.portfolio.taskscheduler.dto.CreateTaskRequest;
import com.portfolio.taskscheduler.dto.TaskDTO;
import com.portfolio.taskscheduler.model.Task;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class TaskMapper {

    public TaskDTO toDTO(Task task) {
        if (task == null) {
            return null;
        }

        return new TaskDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueAt(),
                task.getPriority(),
                task.isCompleted()
        );
    }

    public Task toEntity(TaskDTO taskDTO) {
        if (taskDTO == null) {
            return null;
        }

        Task task = new Task();
        task.setId(taskDTO.getId());
        task.setTitle(taskDTO.getTitle());
        task.setDescription(taskDTO.getDescription());
        task.setDueAt(taskDTO.getDueAt());
        task.setPriority(taskDTO.getPriority());
        task.setCompleted(taskDTO.isCompleted());

        return task;
    }

    public Task toEntity(CreateTaskRequest createRequest) {
        if (createRequest == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(createRequest.getTitle());
        task.setDescription(createRequest.getDescription());
        task.setDueAt(createRequest.getDueAt());
        task.setPriority(createRequest.getPriority());
        task.setCompleted(false); // New tasks are always incomplete

        return task;
    }

    public List<TaskDTO> toDTOList(List<Task> tasks) {
        if (tasks == null) {
            return null;
        }

        return tasks.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<Task> toEntityList(List<TaskDTO> taskDTOs) {
        if (taskDTOs == null) {
            return null;
        }

        return taskDTOs.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}

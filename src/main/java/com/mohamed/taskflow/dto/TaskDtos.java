package com.mohamed.taskflow.dto;

import com.mohamed.taskflow.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class TaskDtos {

    public record CreateTaskRequest(
            @NotBlank String title,
            String description
    ) {}

    public record UpdateTaskRequest(
            String title,
            String description,
            TaskStatus status
    ) {}

    public record TaskResponse(
            Long id,
            String title,
            String description,
            TaskStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}
}

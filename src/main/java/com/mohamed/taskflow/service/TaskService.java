package com.mohamed.taskflow.service;

import com.mohamed.taskflow.dto.TaskDtos.CreateTaskRequest;
import com.mohamed.taskflow.dto.TaskDtos.TaskResponse;
import com.mohamed.taskflow.dto.TaskDtos.UpdateTaskRequest;
import com.mohamed.taskflow.entity.Task;
import com.mohamed.taskflow.entity.TaskStatus;
import com.mohamed.taskflow.entity.User;
import com.mohamed.taskflow.exception.ApiExceptions.TaskNotFoundException;
import com.mohamed.taskflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request, User owner) {
        Task task = Task.builder()
                .title(request.title())
                .description(request.description())
                .status(TaskStatus.TODO)
                .owner(owner)
                .build();

        return toResponse(taskRepository.save(task));
    }

    public Page<TaskResponse> listTasks(User owner, TaskStatus status, Pageable pageable) {
        Page<Task> page = (status == null)
                ? taskRepository.findByOwnerId(owner.getId(), pageable)
                : taskRepository.findByOwnerIdAndStatus(owner.getId(), status, pageable);
        return page.map(this::toResponse);
    }

    public TaskResponse getTask(Long id, User owner) {
        Task task = taskRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new TaskNotFoundException(id));
        return toResponse(task);
    }

    @Transactional
    public TaskResponse updateTask(Long id, UpdateTaskRequest request, User owner) {
        Task task = taskRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new TaskNotFoundException(id));

        if (request.title() != null) task.setTitle(request.title());
        if (request.description() != null) task.setDescription(request.description());
        if (request.status() != null) task.setStatus(request.status());

        return toResponse(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(Long id, User owner) {
        Task task = taskRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskRepository.delete(task);
    }

    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}

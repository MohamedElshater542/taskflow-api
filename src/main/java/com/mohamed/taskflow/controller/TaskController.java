package com.mohamed.taskflow.controller;

import com.mohamed.taskflow.dto.TaskDtos.CreateTaskRequest;
import com.mohamed.taskflow.dto.TaskDtos.TaskResponse;
import com.mohamed.taskflow.dto.TaskDtos.UpdateTaskRequest;
import com.mohamed.taskflow.entity.TaskStatus;
import com.mohamed.taskflow.entity.User;
import com.mohamed.taskflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request, currentUser));
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponse>> list(@RequestParam(required = false) TaskStatus status,
                                                     @AuthenticationPrincipal User currentUser,
                                                     Pageable pageable) {
        return ResponseEntity.ok(taskService.listTasks(currentUser, status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> get(@PathVariable Long id,
                                             @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(taskService.getTask(id, currentUser));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponse> update(@PathVariable Long id,
                                                @RequestBody UpdateTaskRequest request,
                                                @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(taskService.updateTask(id, request, currentUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                        @AuthenticationPrincipal User currentUser) {
        taskService.deleteTask(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}

package com.mohamed.taskflow.service;

import com.mohamed.taskflow.dto.TaskDtos.CreateTaskRequest;
import com.mohamed.taskflow.dto.TaskDtos.TaskResponse;
import com.mohamed.taskflow.entity.Role;
import com.mohamed.taskflow.entity.Task;
import com.mohamed.taskflow.entity.TaskStatus;
import com.mohamed.taskflow.entity.User;
import com.mohamed.taskflow.exception.ApiExceptions.TaskNotFoundException;
import com.mohamed.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private User owner;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).fullName("Owner").email("owner@test.com")
                .password("x").role(Role.USER).build();
    }

    @Test
    void createTaskPersistsAndReturnsResponse() {
        CreateTaskRequest request = new CreateTaskRequest("Write report", "Q3 summary");

        Task saved = Task.builder()
                .id(10L).title("Write report").description("Q3 summary")
                .status(TaskStatus.TODO).owner(owner).build();

        when(taskRepository.save(any(Task.class))).thenReturn(saved);

        TaskResponse response = taskService.createTask(request, owner);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void getTaskThrowsWhenNotOwnedByUser() {
        when(taskRepository.findByIdAndOwnerId(99L, owner.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTask(99L, owner))
                .isInstanceOf(TaskNotFoundException.class);
    }
}

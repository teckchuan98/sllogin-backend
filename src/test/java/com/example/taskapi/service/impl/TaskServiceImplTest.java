package com.example.taskapi.service.impl;

import com.example.taskapi.dto.task.AssignTaskRequest;
import com.example.taskapi.dto.task.CreateTaskRequest;
import com.example.taskapi.dto.task.TaskResponse;
import com.example.taskapi.dto.task.UpdateTaskRequest;
import com.example.taskapi.entity.Task;
import com.example.taskapi.entity.User;
import com.example.taskapi.enums.Role;
import com.example.taskapi.enums.TaskStatus;
import com.example.taskapi.exception.ForbiddenException;
import com.example.taskapi.repository.TaskRepository;
import com.example.taskapi.repository.UserRepository;
import com.example.taskapi.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    private TaskServiceImpl taskService;
    private CurrentUser normalUser;
    private CurrentUser adminUser;
    private Task task;
    private User user;

    @BeforeEach
    void setUp() {
        taskService = new TaskServiceImpl(taskRepository, userRepository);
        normalUser = new CurrentUser(2L, "normal", Role.NORMAL, "token");
        adminUser = new CurrentUser(1L, "admin", Role.ADMIN, "token");
        user = new User();
        task = new Task();
        task.setTitle("Test");
        task.setDescription("Test Again");
        task.setStatus(TaskStatus.TODO);
        task.setCreatedBy(user);
    }

    @Test
    void assignTask_whenNormalUser_thenForbidden() {
        AssignTaskRequest request = new AssignTaskRequest();
        request.setAssigneeUserId(1L);
        assertThrows(
                ForbiddenException.class,
                () -> taskService.assignTask(10L, request, normalUser)
        );

        verifyNoInteractions(taskRepository, userRepository);
    }

    @Test
    void createTask_whenNormalUser_thenSuccess(){
        // create all objects
        CreateTaskRequest req = new CreateTaskRequest();
        req.setTitle("Test");
        req.setDescription("Test Again");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponse resp = taskService.createTask(req, normalUser);
        assertEquals(resp.getTitle(), req.getTitle());
        assertEquals(resp.getDescription(), req.getDescription());
    }

    @Test
    void updateTask_whenNormalUser_thenSuccess(){
        when(taskRepository.findById(1L)).thenReturn(Optional.ofNullable(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);


        UpdateTaskRequest tReq = new UpdateTaskRequest();
        tReq.setTitle("Test");
        tReq.setDescription("Test Again");
        tReq.setStatus(TaskStatus.TODO);
        TaskResponse resp =  taskService.updateTask(1L, tReq, normalUser);

        assertEquals(resp.getTitle(), tReq.getTitle());
        assertEquals(resp.getDescription(), tReq.getDescription());
        assertEquals(resp.getStatus(), tReq.getStatus());
    }

    @Test
    void ensureCanCreateUpdateView_whenCurrentUserNull_throwException() {
        UpdateTaskRequest request = new UpdateTaskRequest();
        request.setTitle("Test");
        request.setDescription("Test Again");
        request.setStatus(TaskStatus.TODO);

        assertThrows(ForbiddenException.class, () -> taskService.updateTask(1L, request, null));
    }

    @Test
    void deleteTask_whenAdminUser_thenSuccess(){
        Task t = new Task();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(t));
        assertDoesNotThrow(() -> taskService.deleteTask( 1L, adminUser));
    }

}

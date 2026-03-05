package com.example.taskapi.service;

import com.example.taskapi.dto.task.AssignTaskRequest;
import com.example.taskapi.dto.task.CreateTaskRequest;
import com.example.taskapi.dto.task.TaskListResponse;
import com.example.taskapi.dto.task.TaskResponse;
import com.example.taskapi.dto.task.UpdateTaskRequest;
import com.example.taskapi.security.CurrentUser;
import org.springframework.data.domain.Pageable;

public interface TaskService {

    TaskResponse createTask(CreateTaskRequest request, CurrentUser currentUser);

    TaskResponse updateTask(Long taskId, UpdateTaskRequest request, CurrentUser currentUser);

    TaskResponse getTask(Long taskId, CurrentUser currentUser);

    TaskListResponse getTasks(CurrentUser currentUser, Pageable pageable);

    TaskResponse assignTask(Long taskId, AssignTaskRequest request, CurrentUser currentUser);

    void deleteTask(Long taskId, CurrentUser currentUser);
}

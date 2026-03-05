package com.example.taskapi.controller;

import com.example.taskapi.dto.auth.MessageResponse;
import com.example.taskapi.dto.task.AssignTaskRequest;
import com.example.taskapi.dto.task.CreateTaskRequest;
import com.example.taskapi.dto.task.TaskListResponse;
import com.example.taskapi.dto.task.TaskResponse;
import com.example.taskapi.dto.task.UpdateTaskRequest;
import com.example.taskapi.security.CurrentUser;
import com.example.taskapi.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(request, currentUser(authentication)));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(taskService.updateTask(taskId, request, currentUser(authentication)));
    }

    @PatchMapping("/{taskId}/assign")
    public ResponseEntity<TaskResponse> assignTask(
            @PathVariable Long taskId,
            @Valid @RequestBody AssignTaskRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(taskService.assignTask(taskId, request, currentUser(authentication)));
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long taskId, Authentication authentication) {
        return ResponseEntity.ok(taskService.getTask(taskId, currentUser(authentication)));
    }

    @GetMapping
    public ResponseEntity<TaskListResponse> getTasks(
            @PageableDefault(page = 0, size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Authentication authentication
    ) {
        return ResponseEntity.ok(taskService.getTasks(currentUser(authentication), pageable));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<MessageResponse> deleteTask(@PathVariable Long taskId, Authentication authentication) {
        taskService.deleteTask(taskId, currentUser(authentication));
        return ResponseEntity.ok(new MessageResponse("Task deleted successfully"));
    }

    private CurrentUser currentUser(Authentication authentication) {
        return (CurrentUser) authentication.getPrincipal();
    }
}

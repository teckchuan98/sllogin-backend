package com.example.taskapi.service.impl;

import com.example.taskapi.dto.task.AssignTaskRequest;
import com.example.taskapi.dto.task.CreateTaskRequest;
import com.example.taskapi.dto.task.TaskListResponse;
import com.example.taskapi.dto.task.TaskResponse;
import com.example.taskapi.dto.task.UpdateTaskRequest;
import com.example.taskapi.entity.Task;
import com.example.taskapi.entity.User;
import com.example.taskapi.exception.ApiException;
import com.example.taskapi.exception.ForbiddenException;
import com.example.taskapi.exception.NotFoundException;
import com.example.taskapi.repository.TaskRepository;
import com.example.taskapi.repository.UserRepository;
import com.example.taskapi.security.CurrentUser;
import com.example.taskapi.service.TaskService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class TaskServiceImpl implements TaskService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "status", "createdAt", "updatedAt");

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskServiceImpl(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public TaskResponse createTask(CreateTaskRequest request, CurrentUser currentUser) {
        User creator = getUser(currentUser.getId());

        Task task = new Task();
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription().trim());
        task.setCreatedBy(creator);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request, CurrentUser currentUser) {
        ensureCanCreateUpdateView(currentUser);

        Task task = getTask(taskId);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription().trim());
        task.setStatus(request.getStatus());

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(Long taskId, CurrentUser currentUser) {
        ensureCanCreateUpdateView(currentUser);
        return TaskResponse.from(getTask(taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskListResponse getTasks(CurrentUser currentUser, Pageable pageable) {
        ensureCanCreateUpdateView(currentUser);

        Pageable sanitizedPageable = sanitizePageable(pageable);
        Page<Task> taskPage = taskRepository.findAll(sanitizedPageable);

        List<TaskResponse> tasks = taskPage.getContent()
                .stream()
                .map(TaskResponse::from)
                .toList();

        return new TaskListResponse(
                tasks,
                taskPage.getNumber(),
                taskPage.getSize(),
                taskPage.getTotalElements(),
                taskPage.getTotalPages(),
                taskPage.hasNext()
        );
    }

    @Override
    @Transactional
    public TaskResponse assignTask(Long taskId, AssignTaskRequest request, CurrentUser currentUser) {
        ensureAdmin(currentUser);

        Task task = getTask(taskId);
        User assignee = getUser(request.getAssigneeUserId());
        task.setAssignedTo(assignee);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Override
    @Transactional
    public void deleteTask(Long taskId, CurrentUser currentUser) {
        ensureAdmin(currentUser);
        Task task = getTask(taskId);
        taskRepository.delete(task);
    }

    private Task getTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found: " + taskId));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }

    private void ensureCanCreateUpdateView(CurrentUser currentUser) {
        if (currentUser == null) {
            throw new ForbiddenException("User is not authorized");
        }
    }

    private void ensureAdmin(CurrentUser currentUser) {
        if (!currentUser.isAdmin()) {
            throw new ForbiddenException("Admin role is required for this operation");
        }
    }

    private Pageable sanitizePageable(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Unsupported sort field: " + order.getProperty()
                                + ". Allowed fields: " + ALLOWED_SORT_FIELDS);
            }
        }
        return pageable;
    }
}

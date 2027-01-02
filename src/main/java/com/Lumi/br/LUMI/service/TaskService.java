package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Task;
import com.Lumi.br.LUMI.repository.TaskRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<Task> findAll() {
        return taskRepository.findAllByUserIdOrderByDueDateAscCreatedAtDesc(currentUserId());
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findByIdAndUserId(id, currentUserId());
    }

    public Task save(Task task) {
        task.setId(null);
        task.setUserId(currentUserId());
        if (task.getCompleted() == null) task.setCompleted(false);
        if (task.getPriority() == null || task.getPriority().isBlank()) task.setPriority("medium");
        // projectId is optional; keep as provided
        return taskRepository.save(task);
    }

    public Optional<Task> update(Long id, Task incoming) {
        return taskRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setDescription(incoming.getDescription());
            existing.setCompleted(Boolean.TRUE.equals(incoming.getCompleted()));
            existing.setDueDate(incoming.getDueDate());
            existing.setPriority(incoming.getPriority() == null || incoming.getPriority().isBlank() ? "medium" : incoming.getPriority());
            existing.setCategory(incoming.getCategory());
            existing.setColor(incoming.getColor());
            existing.setProjectId(incoming.getProjectId());
            return taskRepository.save(existing);
        });
    }

    public Optional<Task> setCompleted(Long id, boolean completed) {
        return taskRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setCompleted(completed);
            return taskRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return taskRepository.findByIdAndUserId(id, userId).map(existing -> {
            taskRepository.delete(existing);
            return true;
        }).orElse(false);
    }
}

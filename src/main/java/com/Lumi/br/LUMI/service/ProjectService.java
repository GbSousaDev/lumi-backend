package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.dto.ProjectStatsResponse;
import com.Lumi.br.LUMI.model.Project;
import com.Lumi.br.LUMI.model.Task;
import com.Lumi.br.LUMI.repository.ProjectRepository;
import com.Lumi.br.LUMI.repository.TaskRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<ProjectStatsResponse> findAllWithStats() {
        UUID userId = currentUserId();
        return projectRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(p -> {
            long total = taskRepository.countByUserIdAndProjectId(userId, p.getId());
            long done = taskRepository.countByUserIdAndProjectIdAndCompletedTrue(userId, p.getId());
            int progress = total == 0 ? 0 : (int) Math.round((done * 100.0) / total);
            return new ProjectStatsResponse(p.getId(), p.getName(), p.getDescription(), p.getColor(), p.getStatus(), total, done, progress);
        }).toList();
    }

    public Optional<Project> findById(Long id) {
        return projectRepository.findByIdAndUserId(id, currentUserId());
    }

    public Project save(Project project) {
        project.setId(null);
        project.setUserId(currentUserId());
        if (project.getStatus() == null || project.getStatus().isBlank()) project.setStatus("active");
        if (project.getColor() == null || project.getColor().isBlank()) project.setColor("#792BFF");
        return projectRepository.save(project);
    }

    public Optional<Project> update(Long id, Project incoming) {
        return projectRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setName(incoming.getName());
            existing.setDescription(incoming.getDescription());
            existing.setColor(incoming.getColor() == null || incoming.getColor().isBlank() ? existing.getColor() : incoming.getColor());
            existing.setStatus(incoming.getStatus() == null || incoming.getStatus().isBlank() ? existing.getStatus() : incoming.getStatus());
            return projectRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return projectRepository.findByIdAndUserId(id, userId).map(existing -> {
            // detach tasks from deleted project
            List<Task> tasks = taskRepository.findAllByUserIdOrderByDueDateAscCreatedAtDesc(userId).stream()
                    .filter(t -> id.equals(t.getProjectId())).toList();
            for (Task t : tasks) { t.setProjectId(null); }
            if (!tasks.isEmpty()) taskRepository.saveAll(tasks);
            projectRepository.delete(existing);
            return true;
        }).orElse(false);
    }
}

package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByUserIdOrderByDueDateAscCreatedAtDesc(UUID userId);
    Optional<Task> findByIdAndUserId(Long id, UUID userId);
    long countByUserIdAndProjectId(UUID userId, Long projectId);
    long countByUserIdAndProjectIdAndCompletedTrue(UUID userId, Long projectId);
}

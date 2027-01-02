package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Project> findByIdAndUserId(Long id, UUID userId);
}

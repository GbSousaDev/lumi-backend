package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findAllByUserIdOrderByDeadlineAscCreatedAtDesc(UUID userId);
    Optional<Goal> findByIdAndUserId(Long id, UUID userId);
}

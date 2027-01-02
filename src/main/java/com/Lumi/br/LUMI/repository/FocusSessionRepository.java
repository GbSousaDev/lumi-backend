package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.FocusSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {
    List<FocusSession> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<FocusSession> findByIdAndUserId(Long id, UUID userId);
}

package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HabitRepository extends JpaRepository<Habit, Long> {
    List<Habit> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Habit> findByIdAndUserId(Long id, UUID userId);
}

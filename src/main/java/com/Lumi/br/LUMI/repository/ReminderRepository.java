package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findAllByUserIdOrderByReminderTimeAsc(UUID userId);

    Optional<Reminder> findByIdAndUserId(Long id, UUID userId);

    List<Reminder> findByUserIdAndCompletedFalseAndReminderTimeLessThanEqual(UUID userId, LocalDateTime now);

    // Used by scheduler (global)
    List<Reminder> findByCompletedFalseAndReminderTimeLessThanEqual(LocalDateTime now);
}

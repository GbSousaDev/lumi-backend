package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.HabitEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HabitEntryRepository extends JpaRepository<HabitEntry, Long> {
    Optional<HabitEntry> findByHabitIdAndEntryDateAndUserId(Long habitId, LocalDate entryDate, UUID userId);
    List<HabitEntry> findAllByUserIdAndEntryDateBetween(UUID userId, LocalDate from, LocalDate to);
    List<HabitEntry> findAllByHabitIdAndUserId(Long habitId, UUID userId);
    void deleteByHabitIdAndUserId(Long habitId, UUID userId);
}

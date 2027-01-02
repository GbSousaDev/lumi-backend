package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.dto.HabitStatsResponse;
import com.Lumi.br.LUMI.model.Habit;
import com.Lumi.br.LUMI.model.HabitEntry;
import com.Lumi.br.LUMI.repository.HabitEntryRepository;
import com.Lumi.br.LUMI.repository.HabitRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HabitService {
    private final HabitRepository habitRepository;
    private final HabitEntryRepository habitEntryRepository;

    public HabitService(HabitRepository habitRepository, HabitEntryRepository habitEntryRepository) {
        this.habitRepository = habitRepository;
        this.habitEntryRepository = habitEntryRepository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<HabitStatsResponse> findAllWithStats() {
        UUID userId = currentUserId();
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(6);
        List<Habit> habits = habitRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        List<HabitEntry> entries = habitEntryRepository.findAllByUserIdAndEntryDateBetween(userId, from.minusDays(400), today);
        Map<Long, List<HabitEntry>> byHabit = entries.stream()
                .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                .collect(Collectors.groupingBy(HabitEntry::getHabitId));

        List<HabitStatsResponse> out = new ArrayList<>();
        for (Habit h : habits) {
            List<HabitEntry> he = byHabit.getOrDefault(h.getId(), List.of());
            Set<LocalDate> dates = he.stream().map(HabitEntry::getEntryDate).filter(Objects::nonNull).collect(Collectors.toSet());
            boolean completedToday = dates.contains(today);
            int streak = calcStreak(dates, today, completedToday);
            List<String> last7 = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                if (dates.contains(d)) last7.add(d.toString());
            }
            out.add(new HabitStatsResponse(h.getId(), h.getName(), h.getDescription(), h.getColor(), h.getActive(),
                    completedToday, streak, last7.size(), last7));
        }
        return out;
    }

    private int calcStreak(Set<LocalDate> dates, LocalDate today, boolean completedToday) {
        int streak = 0;
        LocalDate cursor = completedToday ? today : today.minusDays(1);
        while (dates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    public Optional<Habit> findById(Long id) {
        return habitRepository.findByIdAndUserId(id, currentUserId());
    }

    public Habit save(Habit habit) {
        habit.setId(null);
        habit.setUserId(currentUserId());
        if (habit.getActive() == null) habit.setActive(true);
        if (habit.getColor() == null || habit.getColor().isBlank()) habit.setColor("#22C55E");
        return habitRepository.save(habit);
    }

    public Optional<Habit> update(Long id, Habit incoming) {
        return habitRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setName(incoming.getName());
            existing.setDescription(incoming.getDescription());
            existing.setColor(incoming.getColor() == null || incoming.getColor().isBlank() ? existing.getColor() : incoming.getColor());
            existing.setActive(incoming.getActive() == null ? existing.getActive() : incoming.getActive());
            return habitRepository.save(existing);
        });
    }

    @Transactional
    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return habitRepository.findByIdAndUserId(id, userId).map(existing -> {
            habitEntryRepository.deleteByHabitIdAndUserId(id, userId);
            habitRepository.delete(existing);
            return true;
        }).orElse(false);
    }

    @Transactional
    public Optional<HabitStatsResponse> toggle(Long habitId, LocalDate date) {
        UUID userId = currentUserId();
        Optional<Habit> habitOpt = habitRepository.findByIdAndUserId(habitId, userId);
        if (habitOpt.isEmpty()) return Optional.empty();
        LocalDate target = date != null ? date : LocalDate.now();
        Optional<HabitEntry> existing = habitEntryRepository.findByHabitIdAndEntryDateAndUserId(habitId, target, userId);
        if (existing.isPresent()) {
            HabitEntry e = existing.get();
            e.setCompleted(!Boolean.TRUE.equals(e.getCompleted()));
            habitEntryRepository.save(e);
        } else {
            HabitEntry e = new HabitEntry();
            e.setHabitId(habitId);
            e.setUserId(userId);
            e.setEntryDate(target);
            e.setCompleted(true);
            habitEntryRepository.save(e);
        }
        // return fresh stats for this habit
        return findAllWithStats().stream().filter(h -> h.id().equals(habitId)).findFirst();
    }
}

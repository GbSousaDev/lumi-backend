package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Goal;
import com.Lumi.br.LUMI.repository.GoalRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GoalService {
    private final GoalRepository goalRepository;

    public GoalService(GoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<Goal> findAll() {
        return goalRepository.findAllByUserIdOrderByDeadlineAscCreatedAtDesc(currentUserId());
    }

    public Optional<Goal> findById(Long id) {
        return goalRepository.findByIdAndUserId(id, currentUserId());
    }

    public Goal save(Goal goal) {
        goal.setId(null);
        goal.setUserId(currentUserId());
        if (goal.getCompleted() == null) goal.setCompleted(false);
        if (goal.getCurrentValue() == null) goal.setCurrentValue(0.0);
        if (goal.getColor() == null || goal.getColor().isBlank()) goal.setColor("#792BFF");
        normalizeCompletion(goal);
        return goalRepository.save(goal);
    }

    public Optional<Goal> update(Long id, Goal incoming) {
        return goalRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setDescription(incoming.getDescription());
            existing.setTargetValue(incoming.getTargetValue());
            existing.setCurrentValue(incoming.getCurrentValue() == null ? 0.0 : incoming.getCurrentValue());
            existing.setUnit(incoming.getUnit());
            existing.setDeadline(incoming.getDeadline());
            existing.setColor(incoming.getColor() == null || incoming.getColor().isBlank() ? existing.getColor() : incoming.getColor());
            existing.setCompleted(Boolean.TRUE.equals(incoming.getCompleted()));
            normalizeCompletion(existing);
            return goalRepository.save(existing);
        });
    }

    public Optional<Goal> setCompleted(Long id, boolean completed) {
        return goalRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setCompleted(completed);
            if (completed && existing.getTargetValue() != null && (existing.getCurrentValue() == null || existing.getCurrentValue() < existing.getTargetValue())) {
                existing.setCurrentValue(existing.getTargetValue());
            }
            return goalRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return goalRepository.findByIdAndUserId(id, userId).map(existing -> {
            goalRepository.delete(existing);
            return true;
        }).orElse(false);
    }

    private void normalizeCompletion(Goal goal) {
        if (Boolean.TRUE.equals(goal.getCompleted())) return;
        if (goal.getTargetValue() != null && goal.getTargetValue() > 0 && goal.getCurrentValue() != null && goal.getCurrentValue() >= goal.getTargetValue()) {
            goal.setCompleted(true);
        }
    }
}

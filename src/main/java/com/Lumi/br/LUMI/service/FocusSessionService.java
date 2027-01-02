package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.FocusSession;
import com.Lumi.br.LUMI.repository.FocusSessionRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class FocusSessionService {
    private final FocusSessionRepository repository;

    public FocusSessionService(FocusSessionRepository repository) {
        this.repository = repository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<FocusSession> findAll() {
        return repository.findAllByUserIdOrderByCreatedAtDesc(currentUserId());
    }

    public Optional<FocusSession> findById(Long id) {
        return repository.findByIdAndUserId(id, currentUserId());
    }

    public FocusSession save(FocusSession session) {
        session.setId(null);
        session.setUserId(currentUserId());
        if (session.getPlannedMinutes() == null || session.getPlannedMinutes() <= 0) session.setPlannedMinutes(25);
        if (session.getActualMinutes() == null || session.getActualMinutes() < 0) session.setActualMinutes(0);
        if (session.getCompleted() == null) session.setCompleted(false);
        return repository.save(session);
    }

    public Optional<FocusSession> update(Long id, FocusSession incoming) {
        return repository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setPlannedMinutes(incoming.getPlannedMinutes() == null || incoming.getPlannedMinutes() <= 0 ? 25 : incoming.getPlannedMinutes());
            existing.setActualMinutes(incoming.getActualMinutes() == null || incoming.getActualMinutes() < 0 ? 0 : incoming.getActualMinutes());
            existing.setStartedAt(incoming.getStartedAt());
            existing.setEndedAt(incoming.getEndedAt());
            existing.setCompleted(Boolean.TRUE.equals(incoming.getCompleted()));
            existing.setNotes(incoming.getNotes());
            return repository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return repository.findByIdAndUserId(id, userId).map(existing -> {
            repository.delete(existing);
            return true;
        }).orElse(false);
    }
}

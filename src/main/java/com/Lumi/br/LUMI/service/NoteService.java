package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Note;
import com.Lumi.br.LUMI.repository.NoteRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class NoteService {
    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<Note> findAll() {
        return noteRepository.findAllByUserIdOrderByPinnedDescUpdatedAtDesc(currentUserId());
    }

    public Optional<Note> findById(Long id) {
        return noteRepository.findByIdAndUserId(id, currentUserId());
    }

    public Note save(Note note) {
        note.setId(null);
        note.setUserId(currentUserId());
        if (note.getPinned() == null) note.setPinned(false);
        if (note.getColor() == null || note.getColor().isBlank()) note.setColor("#792BFF");
        return noteRepository.save(note);
    }

    public Optional<Note> update(Long id, Note incoming) {
        return noteRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setContent(incoming.getContent());
            existing.setColor(incoming.getColor() == null || incoming.getColor().isBlank() ? existing.getColor() : incoming.getColor());
            existing.setPinned(Boolean.TRUE.equals(incoming.getPinned()));
            return noteRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return noteRepository.findByIdAndUserId(id, userId).map(existing -> {
            noteRepository.delete(existing);
            return true;
        }).orElse(false);
    }
}

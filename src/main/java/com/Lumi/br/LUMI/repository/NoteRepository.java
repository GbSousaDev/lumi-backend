package com.Lumi.br.LUMI.repository;

import com.Lumi.br.LUMI.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findAllByUserIdOrderByPinnedDescUpdatedAtDesc(UUID userId);
    Optional<Note> findByIdAndUserId(Long id, UUID userId);
}

package com.Lumi.br.LUMI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_focus_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FocusSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String title;

    @Column(name = "planned_minutes", nullable = false)
    private Integer plannedMinutes = 25;

    @Column(name = "actual_minutes", nullable = false)
    private Integer actualMinutes = 0;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (plannedMinutes == null || plannedMinutes <= 0) plannedMinutes = 25;
        if (actualMinutes == null || actualMinutes < 0) actualMinutes = 0;
        if (completed == null) completed = false;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
        if (plannedMinutes == null || plannedMinutes <= 0) plannedMinutes = 25;
        if (actualMinutes == null || actualMinutes < 0) actualMinutes = 0;
        if (completed == null) completed = false;
    }
}

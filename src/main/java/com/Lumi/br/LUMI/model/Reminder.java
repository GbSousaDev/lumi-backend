package com.Lumi.br.LUMI.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_reminders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Column(name = "reminder_time", nullable = false)
    private LocalDateTime reminderTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "color")
    private String color = "#792BFF";

    @Column(name = "type")
    private String type = "reminder"; // reminder | event

    @Column(name = "category")
    private String category = "Pessoal";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (completed == null) completed = false;
        if (color == null || color.isBlank()) color = "#792BFF";
        if (type == null || type.isBlank()) type = "reminder";
        if (category == null || category.isBlank()) category = "Pessoal";
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
        if (completed == null) completed = false;
        if (color == null || color.isBlank()) color = "#792BFF";
        if (type == null || type.isBlank()) type = "reminder";
        if (category == null || category.isBlank()) category = "Pessoal";
    }
}

package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);

    private final ReminderRepository reminderRepository;
    private final NotionIntegrationService notionIntegrationService;

    public ReminderService(ReminderRepository reminderRepository, NotionIntegrationService notionIntegrationService) {
        this.reminderRepository = reminderRepository;
        this.notionIntegrationService = notionIntegrationService;
    }

    private UUID currentUserId() {
        UUID id = AuthUser.id();
        if (id == null) throw new IllegalStateException("Usuario nao autenticado");
        return id;
    }

    public List<Reminder> findAll() {
        return reminderRepository.findAllByUserIdOrderByReminderTimeAsc(currentUserId());
    }

    public Optional<Reminder> findById(Long id) {
        return reminderRepository.findByIdAndUserId(id, currentUserId());
    }

    public Reminder save(Reminder reminder) {
        UUID userId = currentUserId();
        reminder.setId(null); // never trust client-provided id on create
        reminder.setUserId(userId);
        if (reminder.getCreatedBy() == null || reminder.getCreatedBy().isBlank()) {
            String email = AuthUser.email();
            reminder.setCreatedBy(email != null ? email : "lumi-web");
        }
        if (reminder.getColor() == null || reminder.getColor().isBlank()) reminder.setColor("#792BFF");
        if (reminder.getType() == null || reminder.getType().isBlank()) reminder.setType("reminder");
        if (reminder.getCategory() == null || reminder.getCategory().isBlank()) reminder.setCategory("Pessoal");
        if (reminder.getRecurrenceType() == null || reminder.getRecurrenceType().isBlank()) reminder.setRecurrenceType("none");
        Reminder saved = reminderRepository.save(reminder);
        try {
            String notionPageId = notionIntegrationService.syncReminderToNotion(saved);
            if (notionPageId != null && !notionPageId.isBlank() && !notionPageId.equals(saved.getNotionPageId())) {
                saved.setNotionPageId(notionPageId);
                saved = reminderRepository.save(saved);
            }
        } catch (Exception e) {
            log.warn("Notion sync skipped/failed for reminder id={}: {}", saved.getId(), e.getMessage());
        }
        return saved;
    }

    public Optional<Reminder> update(Long id, Reminder incoming) {
        return reminderRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setDescription(incoming.getDescription());
            existing.setReminderTime(incoming.getReminderTime());
            existing.setEndTime(incoming.getEndTime());
            existing.setCompleted(Boolean.TRUE.equals(incoming.getCompleted()));
            if (incoming.getColor() != null && !incoming.getColor().isBlank()) {
                existing.setColor(incoming.getColor());
            }
            if (incoming.getType() != null && !incoming.getType().isBlank()) {
                existing.setType(incoming.getType());
            }
            if (incoming.getCategory() != null && !incoming.getCategory().isBlank()) {
                existing.setCategory(incoming.getCategory());
            }
            existing.setRecurrenceType(incoming.getRecurrenceType() == null || incoming.getRecurrenceType().isBlank() ? "none" : incoming.getRecurrenceType());
            existing.setRecurrenceDays(incoming.getRecurrenceDays());
            existing.setRecurrenceUntil(incoming.getRecurrenceUntil());
            existing.setExcludedDates(incoming.getExcludedDates());
            Reminder saved = reminderRepository.save(existing);
            try {
                String notionPageId = notionIntegrationService.syncReminderToNotion(saved);
                if (notionPageId != null && !notionPageId.isBlank() && !notionPageId.equals(saved.getNotionPageId())) {
                    saved.setNotionPageId(notionPageId);
                    saved = reminderRepository.save(saved);
                }
            } catch (Exception e) {
                log.warn("Notion sync skipped/failed for reminder id={}: {}", saved.getId(), e.getMessage());
            }
            return saved;
        });
    }

    public Optional<Reminder> setCompleted(Long id, boolean completed) {
        return reminderRepository.findByIdAndUserId(id, currentUserId()).map(existing -> {
            existing.setCompleted(completed);
            return reminderRepository.save(existing);
        });
    }

    public boolean delete(Long id) {
        UUID userId = currentUserId();
        return reminderRepository.findByIdAndUserId(id, userId).map(existing -> {
            reminderRepository.delete(existing);
            return true;
        }).orElse(false);
    }
}

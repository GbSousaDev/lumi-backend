package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);

    private final ReminderRepository reminderRepository;
    private final NotionIntegrationService notionIntegrationService;

    public ReminderService(ReminderRepository reminderRepository, NotionIntegrationService notionIntegrationService) {
        this.reminderRepository = reminderRepository;
        this.notionIntegrationService = notionIntegrationService;
    }

    public List<Reminder> findAll() {
        return reminderRepository.findAllByOrderByReminderTimeAsc();
    }

    public Optional<Reminder> findById(Long id) {
        return reminderRepository.findById(id);
    }

    public Reminder save(Reminder reminder) {
        reminder.setId(null); // never trust client-provided id on create
        Reminder saved = reminderRepository.save(reminder);
        try {
            notionIntegrationService.syncReminderToNotion(saved);
        } catch (Exception e) {
            log.warn("Notion sync skipped/failed for reminder id={}: {}", saved.getId(), e.getMessage());
        }
        return saved;
    }

    public Optional<Reminder> update(Long id, Reminder incoming) {
        return reminderRepository.findById(id).map(existing -> {
            existing.setTitle(incoming.getTitle());
            existing.setDescription(incoming.getDescription());
            existing.setReminderTime(incoming.getReminderTime());
            existing.setCompleted(Boolean.TRUE.equals(incoming.getCompleted()));
            existing.setCreatedBy(incoming.getCreatedBy());
            Reminder saved = reminderRepository.save(existing);
            try {
                notionIntegrationService.syncReminderToNotion(saved);
            } catch (Exception e) {
                log.warn("Notion sync skipped/failed for reminder id={}: {}", saved.getId(), e.getMessage());
            }
            return saved;
        });
    }

    public Optional<Reminder> setCompleted(Long id, boolean completed) {
        return reminderRepository.findById(id).map(existing -> {
            existing.setCompleted(completed);
            return reminderRepository.save(existing);
        });
    }

    public void delete(Long id) {
        reminderRepository.deleteById(id);
    }
}

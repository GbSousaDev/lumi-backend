package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class NotificationScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationScheduler.class);

    private final ReminderRepository reminderRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationScheduler(ReminderRepository reminderRepository, SimpMessagingTemplate messagingTemplate) {
        this.reminderRepository = reminderRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedRate = 60000)
    public void checkReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> pendingReminders = reminderRepository.findByCompletedFalseAndReminderTimeLessThanEqual(now);

        for (Reminder reminder : pendingReminders) {
            log.info("Reminder due id={} title='{}'", reminder.getId(), reminder.getTitle());
            try {
                messagingTemplate.convertAndSend("/topic/reminders", reminder);
            } catch (Exception e) {
                log.warn("WebSocket notify failed for reminder id={}: {}", reminder.getId(), e.getMessage());
            }
            reminder.setCompleted(true);
            reminderRepository.save(reminder);
        }
    }
}

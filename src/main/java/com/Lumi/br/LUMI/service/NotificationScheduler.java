package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class NotificationScheduler {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Scheduled(fixedRate = 60000) // Roda a cada 1 minuto
    public void checkReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> pendingReminders = reminderRepository.findByCompletedFalseAndReminderTimeLessThanEqual(now);

        for (Reminder reminder : pendingReminders) {
            System.out.println("🔔 [ALERTE O BUGIO E O ANDROID!] Chegou a hora do lembrete: " + reminder.getTitle());
            
            // Dispara via WebSocket em tempo real para quem estiver escutando no canal /topic/reminders
            messagingTemplate.convertAndSend("/topic/reminders", reminder);

            reminder.setCompleted(true);
            reminderRepository.save(reminder);
        }
    }
}

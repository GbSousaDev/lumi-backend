package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReminderService {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private NotionIntegrationService notionIntegrationService;

    public List<Reminder> findAll(){
        return reminderRepository.findAll();
    }

    public Optional<Reminder> findById(Long id){
        return reminderRepository.findById(id);
    }

    public Reminder save(Reminder reminder){
        Reminder saved = reminderRepository.save(reminder);
        try {
            notionIntegrationService.syncReminderToNotion(saved);
        } catch (Exception ignored) {}
        return saved;
    }

    public void delete(Long id){
        reminderRepository.deleteById(id);
    }
}

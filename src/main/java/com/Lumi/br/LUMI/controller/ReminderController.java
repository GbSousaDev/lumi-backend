package com.Lumi.br.LUMI.controller;


import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.service.ReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    //GET http://localhost:8080/api/reminders (findAll)
    @GetMapping
    public List<Reminder> getAllReminders() {
        return reminderService.findAll();

    }

    // POST: http://localhost:8080/api/reminders (Creates a reminder - used by Bugio/OpenCode/App)
    @PostMapping
    public ResponseEntity<Reminder> createReminder(@RequestBody Reminder reminder) {

        Reminder savedReminder = reminderService.save(reminder);
        return ResponseEntity.ok(savedReminder);
    }

    // DELETE: http://localhost:8080/api/reminders/{id} (Deletes a reminder)

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id) {
        reminderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}



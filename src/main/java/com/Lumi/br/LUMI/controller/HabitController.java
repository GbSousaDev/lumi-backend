package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.dto.HabitStatsResponse;
import com.Lumi.br.LUMI.model.Habit;
import com.Lumi.br.LUMI.service.HabitService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/habits")
public class HabitController {
    private final HabitService habitService;

    public HabitController(HabitService habitService) {
        this.habitService = habitService;
    }

    @GetMapping
    public List<HabitStatsResponse> getAll() { return habitService.findAllWithStats(); }

    @GetMapping("/{id}")
    public ResponseEntity<Habit> getById(@PathVariable Long id) {
        return habitService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Habit> create(@Valid @RequestBody Habit habit) {
        return ResponseEntity.status(HttpStatus.CREATED).body(habitService.save(habit));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Habit> update(@PathVariable Long id, @Valid @RequestBody Habit habit) {
        return habitService.update(id, habit).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<HabitStatsResponse> toggle(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return habitService.toggle(id, date).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!habitService.delete(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}

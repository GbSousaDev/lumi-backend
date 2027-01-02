package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.model.Goal;
import com.Lumi.br.LUMI.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
public class GoalController {
    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public List<Goal> getAll() { return goalService.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<Goal> getById(@PathVariable Long id) {
        return goalService.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Goal> create(@Valid @RequestBody Goal goal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.save(goal));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Goal> update(@PathVariable Long id, @Valid @RequestBody Goal goal) {
        return goalService.update(id, goal).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Goal> setCompleted(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean completed = body.getOrDefault("completed", true);
        return goalService.setCompleted(id, completed).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!goalService.delete(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}

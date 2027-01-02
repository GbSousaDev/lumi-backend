package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.model.FocusSession;
import com.Lumi.br.LUMI.service.FocusSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/focus-sessions")
public class FocusSessionController {
    private final FocusSessionService service;

    public FocusSessionController(FocusSessionService service) {
        this.service = service;
    }

    @GetMapping
    public List<FocusSession> getAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public ResponseEntity<FocusSession> getById(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<FocusSession> create(@RequestBody FocusSession session) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(session));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FocusSession> update(@PathVariable Long id, @RequestBody FocusSession session) {
        return service.update(id, session).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.delete(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}

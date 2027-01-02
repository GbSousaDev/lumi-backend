package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.service.NotionIntegrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/integrations")
public class IntegrationController {

    private final NotionIntegrationService notionIntegrationService;

    public IntegrationController(NotionIntegrationService notionIntegrationService) {
        this.notionIntegrationService = notionIntegrationService;
    }

    @GetMapping("/notion/status")
    public ResponseEntity<Map<String, Object>> notionStatus() {
        boolean configured = notionIntegrationService.isConfigured();
        return ResponseEntity.ok(Map.of(
                "provider", "notion",
                "configured", configured,
                "connected", configured,
                "message", configured
                        ? "Notion configurado no backend. O sync real pode ser feito ao criar/editar lembretes e pelo botao 'Sincronizar agora'."
                        : "Notion nao configurado. Defina NOTION_API_TOKEN e NOTION_DATABASE_ID no backend (Render/env)."
        ));
    }

    @PostMapping("/notion/sync")
    public ResponseEntity<Map<String, Object>> syncNow() {
        var result = notionIntegrationService.syncAllForCurrentUser();
        return ResponseEntity.ok(Map.of(
                "provider", "notion",
                "configured", notionIntegrationService.isConfigured(),
                "synced", result.synced(),
                "failed", result.failed(),
                "skipped", result.skipped(),
                "message", result.message()
        ));
    }
}

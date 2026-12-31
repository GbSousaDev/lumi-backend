package com.Lumi.br.LUMI.controller;

import com.Lumi.br.LUMI.service.NotionIntegrationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
                "connected", false,
                "message", configured
                        ? "Credenciais Notion configuradas no backend (sync básico ativo). OAuth/conexão por usuário ainda pendente."
                        : "Notion não configurado. Defina NOTION_API_TOKEN e NOTION_DATABASE_ID no backend."
        ));
    }
}

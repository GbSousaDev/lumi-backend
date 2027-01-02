package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import com.Lumi.br.LUMI.security.AuthUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotionIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(NotionIntegrationService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final ReminderRepository reminderRepository;
    private final String notionToken;
    private final String notionDatabaseId;

    public NotionIntegrationService(
            ReminderRepository reminderRepository,
            @Value("${notion.api.token:}") String notionToken,
            @Value("${notion.database.id:}") String notionDatabaseId) {
        this.reminderRepository = reminderRepository;
        this.notionToken = notionToken == null ? "" : notionToken.trim();
        this.notionDatabaseId = notionDatabaseId == null ? "" : notionDatabaseId.trim();
    }

    public boolean isConfigured() {
        return !notionToken.isBlank() && !notionDatabaseId.isBlank()
                && !notionToken.contains("sua_integration")
                && !notionDatabaseId.contains("seu_database_id");
    }

    public String syncReminderToNotion(Reminder reminder) {
        if (!isConfigured()) {
            return null; // Not configured: skip silently (no fake "connected" state)
        }
        try {
            String pageId = syncReminderToNotionStrict(reminder);
            log.info("Notion sync ok for reminder id={} pageId={}", reminder.getId(), pageId);
            return pageId;
        } catch (Exception e) {
            log.warn("Notion sync failed for reminder id={}: {}", reminder.getId(), e.getMessage());
            return null;
        }
    }

    public String syncReminderToNotionStrict(Reminder reminder) {
        if (!isConfigured()) {
            throw new IllegalStateException("Notion nao configurado no backend.");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(notionToken);
        headers.set("Notion-Version", "2022-06-28");

        Map<String, Object> properties = new HashMap<>();
        properties.put("Name", Map.of("title", List.of(Map.of("text", Map.of("content", reminder.getTitle() == null ? "(sem titulo)" : reminder.getTitle())))));

        StringBuilder desc = new StringBuilder();
        if (reminder.getDescription() != null && !reminder.getDescription().isBlank()) {
            desc.append(reminder.getDescription().trim());
        }
        if (reminder.getCategory() != null && !reminder.getCategory().isBlank()) {
            if (desc.length() > 0) desc.append("\n");
            desc.append("Categoria: ").append(reminder.getCategory());
        }
        if (reminder.getType() != null && !reminder.getType().isBlank()) {
            if (desc.length() > 0) desc.append("\n");
            desc.append("Tipo: ").append(reminder.getType());
        }
        if (reminder.getRecurrenceType() != null && "weekly".equalsIgnoreCase(reminder.getRecurrenceType())) {
            if (desc.length() > 0) desc.append("\n");
            desc.append("Recorrencia: semanal");
            if (reminder.getRecurrenceDays() != null && !reminder.getRecurrenceDays().isBlank()) {
                desc.append(" (dias ").append(reminder.getRecurrenceDays()).append(")");
            }
        }
        if (desc.length() > 0) {
            properties.put("Description", Map.of("rich_text", List.of(Map.of("text", Map.of("content", desc.toString())))));
        } else {
            properties.put("Description", Map.of("rich_text", List.of()));
        }
        if (reminder.getReminderTime() != null) {
            Map<String, Object> date = new HashMap<>();
            date.put("start", reminder.getReminderTime().toString());
            if (reminder.getEndTime() != null) date.put("end", reminder.getEndTime().toString());
            else date.put("end", null);
            properties.put("Reminder Time", Map.of("date", date));
        }

        // Update existing page when we already have notion_page_id, otherwise create.
        String existingPageId = reminder.getNotionPageId();
        boolean isUpdate = existingPageId != null && !existingPageId.isBlank();
        Map<String, Object> body = new HashMap<>();
        body.put("properties", properties);
        if (!isUpdate) {
            body.put("parent", Map.of("database_id", notionDatabaseId));
        }

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response;
        try {
            if (isUpdate) {
                response = restTemplate.exchange("https://api.notion.com/v1/pages/" + existingPageId, HttpMethod.PATCH, entity, Map.class);
            } else {
                response = restTemplate.postForEntity("https://api.notion.com/v1/pages", entity, Map.class);
            }
        } catch (Exception e) {
            // If stored page id is stale, fallback to create once.
            if (isUpdate) {
                Map<String, Object> createBody = new HashMap<>();
                createBody.put("parent", Map.of("database_id", notionDatabaseId));
                createBody.put("properties", properties);
                response = restTemplate.postForEntity("https://api.notion.com/v1/pages", new HttpEntity<>(createBody, headers), Map.class);
            } else {
                throw e;
            }
        }

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Notion retornou status " + response.getStatusCode().value());
        }
        Object id = response.getBody() != null ? response.getBody().get("id") : null;
        return id == null ? existingPageId : String.valueOf(id);
    }

    public SyncResult syncAllForCurrentUser() {
        if (!isConfigured()) {
            return new SyncResult(0, 0, 0, "Notion nao configurado. Defina NOTION_API_TOKEN e NOTION_DATABASE_ID no backend.");
        }
        UUID userId = AuthUser.id();
        if (userId == null) {
            return new SyncResult(0, 0, 0, "Usuario nao autenticado.");
        }
        List<Reminder> reminders = reminderRepository.findAllByUserIdOrderByReminderTimeAsc(userId);
        int synced = 0;
        int failed = 0;
        for (Reminder reminder : reminders) {
            try {
                String pageId = syncReminderToNotionStrict(reminder);
                if (pageId != null && !pageId.isBlank() && !pageId.equals(reminder.getNotionPageId())) {
                    reminder.setNotionPageId(pageId);
                    reminderRepository.save(reminder);
                }
                synced++;
            } catch (Exception e) {
                failed++;
                log.warn("Notion bulk sync failed for reminder id={}: {}", reminder.getId(), e.getMessage());
            }
        }
        String message = failed == 0
                ? "Sincronizacao concluida. " + synced + " item(ns) sincronizado(s) no Notion (sem duplicar)."
                : "Sincronizacao parcial: " + synced + " sincronizado(s), " + failed + " falharam.";
        return new SyncResult(synced, failed, 0, message);
    }

    public record SyncResult(int synced, int failed, int skipped, String message) {}
}

package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotionIntegrationService {

    private static final Logger log = LoggerFactory.getLogger(NotionIntegrationService.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final String notionToken;
    private final String notionDatabaseId;

    public NotionIntegrationService(
            @Value("${notion.api.token:}") String notionToken,
            @Value("${notion.database.id:}") String notionDatabaseId) {
        this.notionToken = notionToken == null ? "" : notionToken.trim();
        this.notionDatabaseId = notionDatabaseId == null ? "" : notionDatabaseId.trim();
    }

    public boolean isConfigured() {
        return !notionToken.isBlank() && !notionDatabaseId.isBlank()
                && !notionToken.contains("sua_integration")
                && !notionDatabaseId.contains("seu_database_id");
    }

    public void syncReminderToNotion(Reminder reminder) {
        if (!isConfigured()) {
            return; // Not configured: skip silently (no fake "connected" state)
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(notionToken);
            headers.set("Notion-Version", "2022-06-28");

            Map<String, Object> body = new HashMap<>();
            body.put("parent", Map.of("database_id", notionDatabaseId));

            Map<String, Object> properties = new HashMap<>();
            properties.put("Name", Map.of("title", List.of(Map.of("text", Map.of("content", reminder.getTitle())))));

            if (reminder.getDescription() != null && !reminder.getDescription().isBlank()) {
                properties.put("Description", Map.of("rich_text", List.of(Map.of("text", Map.of("content", reminder.getDescription())))));
            }
            if (reminder.getReminderTime() != null) {
                properties.put("Reminder Time", Map.of("date", Map.of("start", reminder.getReminderTime().toString())));
            }

            body.put("properties", properties);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity("https://api.notion.com/v1/pages", entity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Notion sync ok for reminder id={}", reminder.getId());
            } else {
                log.warn("Notion sync returned status={} for reminder id={}", response.getStatusCode(), reminder.getId());
            }
        } catch (Exception e) {
            log.warn("Notion sync failed for reminder id={}: {}", reminder.getId(), e.getMessage());
        }
    }
}

package com.Lumi.br.LUMI.service;

import com.Lumi.br.LUMI.model.Reminder;
import com.Lumi.br.LUMI.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotionIntegrationService {

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private org.springframework.messaging.simp.SimpMessagingTemplate messagingTemplate;

    // Chaves de configuração do Notion (Você poderá preencher com sua Integration Token e Database ID)
    private final String NOTION_TOKEN = "secret_sua_integration_token_aqui";
    private final String NOTION_DATABASE_ID = "seu_database_id_aqui";

    // Método chamado quando um lembrete é criado para sincronizar com o Notion
    public void syncReminderToNotion(Reminder reminder) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + NOTION_TOKEN);
            headers.set("Notion-Version", "2022-06-28");

            // Monta o corpo da requisição para a API do Notion (Database Pages)
            Map<String, Object> body = new HashMap<>();
            body.put("parent", Map.of("database_id", NOTION_DATABASE_ID));

            Map<String, Object> properties = new HashMap<>();
            properties.put("Title", Map.of("title", List.of(Map.of("text", Map.of("content", reminder.getTitle())))));
            
            if (reminder.getDescription() != null) {
                properties.put("Description", Map.of("rich_text", List.of(Map.of("text", Map.of("content", reminder.getDescription())))));
            }

            body.put("properties", properties);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            
            // Só executa se o token estiver configurado
            if (!NOTION_TOKEN.contains("sua_integration")) {
                restTemplate.postForEntity("https://api.notion.com/v1/pages", entity, String.class);
                System.out.println("📝 [NOTION SYNC] Lembrete sincronizado com sucesso com o Notion!");
            }
        } catch (Exception e) {
            System.out.println("⚠️ [NOTION SYNC] Erro ao sincronizar com Notion (verifique as credenciais): " + e.getMessage());
        }
    }
}

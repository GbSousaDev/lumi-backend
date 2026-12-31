package com.Lumi.br.LUMI.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Habilita um broker simples para enviar mensagens para o destino /topic
        config.enableSimpleBroker("/topic");
        // Prefixo para mensagens que vêm dos clientes para métodos @MessageMapping
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Endpoint onde o Bugio (PC) e o Android vão se conectar via WebSocket
        registry.addEndpoint("/ws-lumialert").setAllowedOriginPatterns("*").withSockJS();
    }
}

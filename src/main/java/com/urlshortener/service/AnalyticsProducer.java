package com.urlshortener.service;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final String TOPIC = "url-analytics";

    public void publishClickEvent(String shortCode, String userAgent, String ipAddress) {
        try {
            String message = String.format("{\"shortCode\":\"%s\", \"userAgent\":\"%s\", \"ipAddress\":\"%s\", \"timestamp\":%d}",
                    shortCode, userAgent, ipAddress, System.currentTimeMillis());
            kafkaTemplate.send(TOPIC, shortCode, message);
        } catch (Exception e) {
            log.error("Failed to publish analytics event for shortCode: {}", shortCode, e);
        }
    }
}

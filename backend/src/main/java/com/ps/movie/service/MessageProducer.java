package com.ps.movie.service;

import com.ps.movie.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendBookingEvent(String eventType, Map<String, Object> bookingData) {
        Map<String, Object> event = Map.of(
                "eventType", eventType,
                "timestamp", System.currentTimeMillis(),
                "data", bookingData
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "booking." + eventType.toLowerCase(), event);
        log.info("Sent booking event: {}", eventType);
    }

    public void sendNotificationEvent(String type, String userId, String message) {
        Map<String, Object> event = Map.of(
                "type", type,
                "userId", userId,
                "message", message,
                "timestamp", System.currentTimeMillis()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "notification." + type.toLowerCase(), event);
        log.info("Sent notification event: {} for user: {}", type, userId);
    }

    public void sendPaymentEvent(String eventType, Map<String, Object> paymentData) {
        Map<String, Object> event = Map.of(
                "eventType", eventType,
                "timestamp", System.currentTimeMillis(),
                "data", paymentData
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "payment." + eventType.toLowerCase(), event);
        log.info("Sent payment event: {}", eventType);
    }
}

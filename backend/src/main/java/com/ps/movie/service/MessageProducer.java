package com.ps.movie.service;

import com.ps.movie.config.KafkaEventConfig;
import com.ps.movie.config.RabbitMQConfig;
import com.ps.movie.event.BookingEvent;
import com.ps.movie.event.NotificationEvent;
import com.ps.movie.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendBookingEvent(String eventType, BookingEvent event) {
        event.setTimestamp(LocalDateTime.now());
        event.setEventType(eventType);

        Map<String, Object> rabbitEvent = Map.of(
                "eventType", eventType,
                "timestamp", System.currentTimeMillis(),
                "bookingId", event.getBookingId() != null ? event.getBookingId().toString() : "",
                "userId", event.getUserId() != null ? event.getUserId().toString() : "",
                "message", event.getMessage() != null ? event.getMessage() : ""
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "booking." + eventType.toLowerCase(), rabbitEvent);

        kafkaTemplate.send(KafkaEventConfig.BOOKING_TOPIC, event.getBookingReference(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) log.error("Kafka booking event failed: {}", ex.getMessage());
                    else log.info("Kafka booking event sent: {} ref={}", eventType, event.getBookingReference());
                });

        log.info("Sent booking event: {} via RabbitMQ + Kafka", eventType);
    }

    public void sendNotificationEvent(NotificationEvent event) {
        event.setTimestamp(LocalDateTime.now());

        Map<String, Object> rabbitEvent = Map.of(
                "type", event.getType(),
                "userId", event.getUserId() != null ? event.getUserId().toString() : "",
                "message", event.getMessage(),
                "timestamp", System.currentTimeMillis()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "notification." + event.getType().toLowerCase(), rabbitEvent);

        kafkaTemplate.send(KafkaEventConfig.NOTIFICATION_TOPIC, event.getType(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) log.error("Kafka notification event failed: {}", ex.getMessage());
                    else log.info("Kafka notification event sent: {}", event.getType());
                });

        log.info("Sent notification event: {} via RabbitMQ + Kafka", event.getType());
    }

    public void sendPaymentEvent(String eventType, PaymentEvent event) {
        event.setTimestamp(LocalDateTime.now());
        event.setEventType(eventType);

        Map<String, Object> rabbitEvent = Map.of(
                "eventType", eventType,
                "timestamp", System.currentTimeMillis(),
                "bookingId", event.getBookingId() != null ? event.getBookingId().toString() : "",
                "amount", event.getAmount() != null ? event.getAmount().toString() : "0",
                "status", event.getStatus() != null ? event.getStatus() : ""
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, "payment." + eventType.toLowerCase(), rabbitEvent);

        kafkaTemplate.send(KafkaEventConfig.PAYMENT_TOPIC, event.getBookingReference(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) log.error("Kafka payment event failed: {}", ex.getMessage());
                    else log.info("Kafka payment event sent: {} ref={}", eventType, event.getBookingReference());
                });

        log.info("Sent payment event: {} via RabbitMQ + Kafka", eventType);
    }
}

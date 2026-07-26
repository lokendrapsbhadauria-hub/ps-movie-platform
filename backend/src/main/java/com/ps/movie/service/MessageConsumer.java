package com.ps.movie.service;

import com.ps.movie.config.KafkaEventConfig;
import com.ps.movie.config.RabbitMQConfig;
import com.ps.movie.event.BookingEvent;
import com.ps.movie.event.NotificationEvent;
import com.ps.movie.event.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageConsumer {

    private final AIRecommendationService recommendationService;

    @RabbitListener(queues = RabbitMQConfig.BOOKING_QUEUE)
    public void handleBookingEventRabbit(Map<String, Object> bookingEvent) {
        log.info("[RabbitMQ] Received booking event: {}", bookingEvent);
        processBookingEvent(bookingEvent);
    }

    @KafkaListener(topics = KafkaEventConfig.BOOKING_TOPIC, groupId = "ps-movie-platform")
    public void handleBookingEventKafka(BookingEvent event, Acknowledgment ack) {
        log.info("[Kafka] Received booking event: {} ref={}", event.getEventType(), event.getBookingReference());
        try {
            if ("CONFIRMED".equals(event.getEventType()) && event.getUserId() != null) {
                recommendationService.updateUserPreferences(event.getUserId());
            }
        } catch (Exception e) {
            log.error("Error processing Kafka booking event: {}", e.getMessage());
        } finally {
            ack.acknowledge();
        }
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotificationEventRabbit(Map<String, Object> notificationEvent) {
        log.info("[RabbitMQ] Received notification event: {}", notificationEvent);
    }

    @KafkaListener(topics = KafkaEventConfig.NOTIFICATION_TOPIC, groupId = "ps-movie-platform")
    public void handleNotificationEventKafka(NotificationEvent event, Acknowledgment ack) {
        log.info("[Kafka] Notification: type={} user={} message={}", event.getType(), event.getUserEmail(), event.getMessage());
        ack.acknowledge();
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    public void handlePaymentEventRabbit(Map<String, Object> paymentEvent) {
        log.info("[RabbitMQ] Received payment event: {}", paymentEvent);
    }

    @KafkaListener(topics = KafkaEventConfig.PAYMENT_TOPIC, groupId = "ps-movie-platform")
    public void handlePaymentEventKafka(PaymentEvent event, Acknowledgment ack) {
        log.info("[Kafka] Payment event: {} ref={} amount={}", event.getEventType(), event.getBookingReference(), event.getAmount());
        ack.acknowledge();
    }

    private void processBookingEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        String userId = (String) event.get("userId");
        if ("CONFIRMED".equals(eventType) && userId != null) {
            try {
                recommendationService.updateUserPreferences(java.util.UUID.fromString(userId));
            } catch (Exception e) {
                log.error("Error updating preferences: {}", e.getMessage());
            }
        }
    }
}

package com.ps.movie.service;

import com.ps.movie.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageConsumer {

    private final AIRecommendationService recommendationService;

    @RabbitListener(queues = RabbitMQConfig.BOOKING_QUEUE)
    public void handleBookingEvent(Map<String, Object> bookingEvent) {
        log.info("Received booking event: {}", bookingEvent);

        String eventType = (String) bookingEvent.get("eventType");
        String userId = (String) bookingEvent.get("userId");

        if ("CONFIRMED".equals(eventType) && userId != null) {
            recommendationService.updateUserPreferences(java.util.UUID.fromString(userId));
        }
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    public void handleNotificationEvent(Map<String, Object> notificationEvent) {
        log.info("Received notification event: {}", notificationEvent);
    }

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    public void handlePaymentEvent(Map<String, Object> paymentEvent) {
        log.info("Received payment event: {}", paymentEvent);
    }
}

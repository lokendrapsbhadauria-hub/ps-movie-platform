package com.ps.movie.event;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    private String type;
    private UUID userId;
    private String userEmail;
    private String subject;
    private String message;
    private String channel;
    private LocalDateTime timestamp;
}

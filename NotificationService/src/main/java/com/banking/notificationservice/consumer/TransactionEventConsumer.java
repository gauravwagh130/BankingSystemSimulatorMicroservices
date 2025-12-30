package com.banking.notificationservice.consumer;

import com.banking.notificationservice.model.TransactionEvent;
import com.banking.notificationservice.service.NotificationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
@Component
public class TransactionEventConsumer {

    private final NotificationService notificationService;
    private static final Logger logger = LoggerFactory.getLogger(TransactionEventConsumer.class);
    public TransactionEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "transaction-events", groupId = "notification-group")
    @CircuitBreaker(name = "notificationCB", fallbackMethod = "fallback")
    @Retry(name = "notificationRetry")
    public void consume(
            TransactionEvent event,
            @Header(name = "correlationId", required = false) String correlationId
    ) {

        if (correlationId != null) {
            MDC.put("correlationId", correlationId);
        }

        try {
            logger.info("Received transaction event {}", event);
            notificationService.sendNotification(event);
        } finally {
            MDC.clear();
        }
    }
    public void fallback(TransactionEvent event, Throwable ex) {
        logger.error("Notification service failed for TXN {} : {}",
                event.getTransactionId(), ex.getMessage());
    }
}

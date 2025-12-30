package com.banking.notificationservice.service;

import com.banking.notificationservice.model.TransactionEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class NotificationServiceTest {

    private final NotificationService notificationService =
            new NotificationService();

    @Test
    void sendNotification_success() {

        TransactionEvent event = new TransactionEvent(
                "TXN-24122025-101",
                "DEPOSIT",
                "GW1329",
                500,
                "SUCCESS"
        );

        assertDoesNotThrow(() ->
                notificationService.sendNotification(event));
    }

}

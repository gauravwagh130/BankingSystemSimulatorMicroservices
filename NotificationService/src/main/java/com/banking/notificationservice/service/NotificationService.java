package com.banking.notificationservice.service;

import com.banking.notificationservice.model.TransactionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    public void sendNotification(TransactionEvent event) {
        logger.info(" Notification Sent ");
        logger.info("TransactionId: {}", event.getTransactionId());
        logger.info("Type: {}", event.getType());
        logger.info("Account: {}", event.getAccountNumber());
        logger.info("Amount: {}", event.getAmount());
        logger.info("Status: {}", event.getStatus());
        logger.info(" Notification delivered successfully ");
    }
}

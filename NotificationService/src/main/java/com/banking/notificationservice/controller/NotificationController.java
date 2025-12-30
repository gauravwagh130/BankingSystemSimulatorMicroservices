package com.banking.notificationservice.controller;

import com.banking.notificationservice.model.TransactionEvent;
import com.banking.notificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(@RequestBody TransactionEvent event) {
        notificationService.sendNotification(event);
        return ResponseEntity.ok("Notification sent successfully");
    }
}

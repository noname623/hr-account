package com.company.hraccount.controller;

import com.company.hraccount.service.notification.NotificationService;
import com.company.hraccount.service.notification.NotificationService.InboxMessage;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/rest/notifications", "/api/notifications"})
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public ResponseEntity<List<InboxMessage>> list() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(notifications.listInbox());
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable("id") UUID id) {
        notifications.markRead(id);
        return ResponseEntity.noContent().build();
    }
}

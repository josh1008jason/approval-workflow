package com.example.approval.infrastructure;

import com.example.approval.application.port.NotificationPort;

/** Demo adapter for the notification port: prints instead of sending email. */
public final class ConsoleNotificationAdapter implements NotificationPort {
    @Override
    public void notify(String message) {
        System.out.println("[notification] " + message);
    }
}

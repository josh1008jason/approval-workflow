package com.example.approval.infrastructure;

import com.example.approval.application.port.NotificationPort;

import java.util.ArrayList;
import java.util.List;

/** Test adapter for the notification port: records messages instead of sending email. */
public final class RecordingNotificationAdapter implements NotificationPort {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void notify(String message) {
        messages.add(message);
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}

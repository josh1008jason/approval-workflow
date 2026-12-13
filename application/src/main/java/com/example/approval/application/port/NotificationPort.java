package com.example.approval.application.port;

/** Outbound port: notifications. Implemented by an adapter (recording, email, ...). */
public interface NotificationPort {
    void notify(String message);
}

package Notification;

/**
 * Channel used to deliver a notification to a recipient. Kept as an interface so tests
 * (or a real SMS/e-mail channel later) can replace the in-memory implementation.
 */
public interface NotificationSender {

    void send(String recipient, String message);
}

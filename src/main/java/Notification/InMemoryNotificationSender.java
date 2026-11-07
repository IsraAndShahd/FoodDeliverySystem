package Notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keeps every sent notification in a list so it can be shown in the GUI or checked in tests.
 */
public class InMemoryNotificationSender implements NotificationSender {

    private final List<String> messages = new ArrayList<String>();

    @Override
    public void send(String recipient, String message) {
        messages.add(recipient + ": " + message);
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }
}

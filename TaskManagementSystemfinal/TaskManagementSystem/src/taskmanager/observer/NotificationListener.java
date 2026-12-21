package taskmanager.observer;

/**
 * OBSERVER PATTERN - second Subject/Observer pair.
 * The NotificationSystem singleton is the Subject; every listener (for example
 * the notification panel of the GUI) gets each message as soon as it is sent.
 */
public interface NotificationListener {
    void onNotification(String message);
}

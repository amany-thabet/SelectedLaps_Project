package taskmanager.observer;

import taskmanager.singleton.NotificationSystem;

/**
 * Concrete Observer: turns every task event into a notification.
 * Because the TaskManager only knows the TaskObserver interface, it does not
 * depend on the notification system at all (loose coupling).
 */
public class NotificationObserver implements TaskObserver {
    @Override
    public void onTaskEvent(TaskEvent event) {
        // forward the readable message to the one and only notification system
        NotificationSystem.getInstance().send(event.getMessage());
    }
}

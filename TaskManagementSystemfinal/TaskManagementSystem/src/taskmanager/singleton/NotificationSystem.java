package taskmanager.singleton;

import taskmanager.observer.NotificationListener;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SINGLETON PATTERN - the only notification channel of the application.
 *
 * Every event of every task goes through this single object, so all
 * notifications share the same history, the same time format and the same
 * listeners (consistent delivery). It is also the Subject of a second
 * Observer relationship: the GUI registers a {@link NotificationListener}.
 */
public final class NotificationSystem {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<String> history = Collections.synchronizedList(new ArrayList<String>());
    private final List<NotificationListener> listeners =
            new CopyOnWriteArrayList<NotificationListener>();

    /** Private constructor: nobody else can create an instance. */
    private NotificationSystem() { }

    /**
     * Initialization-on-demand holder idiom: the instance is created lazily,
     * the first time getInstance() is called, and the JVM guarantees this is
     * thread-safe without any explicit locking.
     */
    private static final class Holder {
        private static final NotificationSystem INSTANCE = new NotificationSystem();
    }

    /** @return the single global instance. */
    public static NotificationSystem getInstance() { return Holder.INSTANCE; }

    /** Registers an observer that wants to receive every notification. */
    public void addListener(NotificationListener listener) { listeners.add(listener); }

    /** Stamps the message with the time, stores it and delivers it to all listeners. */
    public void send(String message) {
        String line = "[" + LocalTime.now().format(TIME) + "] " + message;
        history.add(line);
        for (NotificationListener l : listeners) {
            l.onNotification(line);
        }
    }

    /** @return a copy of every notification sent so far. */
    public List<String> getHistory() {
        synchronized (history) {
            return new ArrayList<String>(history);
        }
    }
}

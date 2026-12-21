package taskmanager.observer;

/**
 * OBSERVER PATTERN - the Observer interface.
 * Anything that wants to be told when tasks change implements this interface
 * and registers itself with {@link taskmanager.singleton.TaskManager}.
 */
public interface TaskObserver {
    /** Called by the Subject every time something happens. */
    void onTaskEvent(TaskEvent event);
}

package taskmanager.observer;

/** The kinds of things that can happen inside the TaskManager. */
public enum EventType {
    USER_ADDED, TASK_ADDED, TASK_REMOVED, TASK_ASSIGNED, STATUS_CHANGED, DEADLINE_ALERT
}

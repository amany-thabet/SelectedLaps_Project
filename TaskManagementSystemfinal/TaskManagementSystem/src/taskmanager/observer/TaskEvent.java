package taskmanager.observer;

import taskmanager.model.Task;

/**
 * Immutable message sent by the Subject (TaskManager) to all its Observers.
 * It says what happened, to which task (may be null) and gives a readable text.
 */
public class TaskEvent {
    private final EventType type;
    private final Task task;       // null for events not related to a task
    private final String message;  // text ready to show to the user

    public TaskEvent(EventType type, Task task, String message) {
        this.type = type;
        this.task = task;
        this.message = message;
    }

    public EventType getType() { return type; }
    public Task getTask() { return task; }
    public String getMessage() { return message; }
}

package taskmanager.proxy;

import taskmanager.model.Status;
import taskmanager.model.Task;
import taskmanager.model.User;

/**
 * PROXY PATTERN - the common interface ("Subject").
 * Both the real object (TaskManager) and its stand-in (TaskServiceProxy)
 * implement it, so the GUI can use either one without knowing which.
 * These are the operations that CHANGE task data and therefore need protection.
 */
public interface TaskService {
    /** Adds a task on behalf of the given user. */
    void addTask(User actor, Task task);

    /** Deletes a task on behalf of the given user. */
    void removeTask(User actor, Task task);

    /** Assigns a task to a team member. */
    void assignTask(User actor, Task task, User assignee);

    /** Changes the status of a task. */
    void changeStatus(User actor, Task task, Status status);
}

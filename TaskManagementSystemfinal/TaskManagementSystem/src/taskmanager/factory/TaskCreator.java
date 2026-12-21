package taskmanager.factory;

import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.time.LocalDate;

/**
 * FACTORY METHOD PATTERN - the abstract "Creator" for tasks.
 *
 * The final method {@link #create} contains the steps shared by every task
 * (validation and id generation). The one step that differs - WHICH class to
 * instantiate - is the abstract "factory method" {@link #createTask}, which
 * every concrete creator (Bug / Feature / Improvement) implements.
 */
public abstract class TaskCreator {

    /**
     * THE FACTORY METHOD: subclasses decide which concrete Task to build.
     *
     * @param extra the type-specific value (severity / business value / target area)
     */
    protected abstract Task createTask(int id, String title, String description,
                                       LocalDate deadline, Priority priority, String extra);

    /**
     * Entry point used by clients: validates the input, generates an id
     * and delegates the object creation to the factory method.
     */
    public final Task create(String title, String description, LocalDate deadline,
                             Priority priority, String extra) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("A task needs a title.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("A task needs a deadline.");
        }
        return createTask(Task.nextId(), title.trim(), description,
                deadline, priority, extra);
    }
}

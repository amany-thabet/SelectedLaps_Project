package taskmanager.model;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Abstract "Product" of the Factory Method pattern for tasks.
 * It holds everything common to all tasks; subclasses (Bug, Feature,
 * Improvement) add one type-specific detail each.
 *
 * PROTOTYPE PATTERN: this class is also the "Prototype" - it implements
 * Cloneable and overrides clone(), so any existing task can produce a copy
 * of itself without the caller knowing its concrete class.
 */
public abstract class Task implements Cloneable {

    /** Source of unique ids for every task (new tasks and clones). */
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    /** @return a new unique task id. */
    public static int nextId() { return NEXT_ID.getAndIncrement(); }

    private int id;                       // unique id (a clone gets a new one)
    private String title;
    private final String description;
    private LocalDate deadline;
    private final Priority priority;
    private Status status = Status.TODO;  // every new task starts as TODO
    private User assignee;                // null until somebody is assigned

    /** Called only by the concrete subclasses. */
    protected Task(int id, String title, String description,
                   LocalDate deadline, Priority priority) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.priority = priority;
    }

    /** @return the concrete type of this task (BUG, FEATURE or IMPROVEMENT). */
    public abstract TaskType getType();

    /** @return a short text with the type-specific detail (severity, value, area). */
    public abstract String getDetails();

    /** A task is overdue if its deadline passed and it is not DONE yet. */
    public boolean isOverdue() {
        return status != Status.DONE && deadline.isBefore(LocalDate.now());
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public User getAssignee() { return assignee; }
    public void setAssignee(User assignee) { this.assignee = assignee; }

    /**
     * PROTOTYPE PATTERN - the cloning operation.
     * super.clone() makes a shallow copy of every field (so the copy keeps the
     * concrete class: a cloned BugTask is a BugTask, with the same severity).
     * Then we reset what must NOT be shared: the copy is a brand-new task, so
     * it gets its own id, a "(copy)" title, status TODO and no assignee.
     */
    @Override
    public Task clone() {
        try {
            Task copy = (Task) super.clone();
            copy.id = nextId();
            copy.title = title + " (copy)";
            copy.status = Status.TODO;
            copy.assignee = null;
            return copy;
        } catch (CloneNotSupportedException e) {
            // cannot happen: this class implements Cloneable
            throw new AssertionError(e);
        }
    }

    @Override
    public String toString() {
        return "#" + id + " [" + getType() + "] " + title;
    }
}

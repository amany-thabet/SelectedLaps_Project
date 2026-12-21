package taskmanager.model;

/**
 * Abstract "Product" of the Factory Method pattern for users.
 * Each role decides what its user is allowed to do, so the rest of the
 * program just asks the user ("can you delete?") instead of checking roles.
 */
public abstract class User {
    private final int id;
    private final String name;

    protected User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /** @return the role of this user. */
    public abstract Role getRole();
    /** @return true if this user may create a task of the given type. */
    public abstract boolean canCreate(TaskType type);
    /** @return true if this user may delete tasks. */
    public abstract boolean canDelete();
    /** @return true if this user may assign tasks to team members. */
    public abstract boolean canAssign();
    /** @return true if this user may change the status of the given task. */
    public abstract boolean canUpdateStatus(Task task);

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() { return name + " (" + getRole() + ")"; }
}

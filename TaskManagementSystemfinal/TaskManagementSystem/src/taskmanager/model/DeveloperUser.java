package taskmanager.model;

/** Concrete product: a developer creates tasks and works on the tasks assigned to him/her. */
public class DeveloperUser extends User {
    public DeveloperUser(int id, String name) { super(id, name); }

    @Override public Role getRole() { return Role.DEVELOPER; }
    @Override public boolean canCreate(TaskType type) { return true; }
    @Override public boolean canDelete() { return false; }
    @Override public boolean canAssign() { return false; }
    /** Only the tasks assigned to this very developer can be updated. */
    @Override public boolean canUpdateStatus(Task task) { return task.getAssignee() == this; }
}

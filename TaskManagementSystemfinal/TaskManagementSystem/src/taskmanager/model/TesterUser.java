package taskmanager.model;

/** Concrete product: a tester reports bugs and updates the tasks assigned to him/her. */
public class TesterUser extends User {
    public TesterUser(int id, String name) { super(id, name); }

    @Override public Role getRole() { return Role.TESTER; }
    /** Testers can only report bugs. */
    @Override public boolean canCreate(TaskType type) { return type == TaskType.BUG; }
    @Override public boolean canDelete() { return false; }
    @Override public boolean canAssign() { return false; }
    @Override public boolean canUpdateStatus(Task task) { return task.getAssignee() == this; }
}

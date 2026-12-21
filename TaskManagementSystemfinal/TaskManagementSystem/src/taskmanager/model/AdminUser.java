package taskmanager.model;

/** Concrete product: the administrator can do everything. */
public class AdminUser extends User {
    public AdminUser(int id, String name) { super(id, name); }

    @Override public Role getRole() { return Role.ADMIN; }
    @Override public boolean canCreate(TaskType type) { return true; }
    @Override public boolean canDelete() { return true; }
    @Override public boolean canAssign() { return true; }
    @Override public boolean canUpdateStatus(Task task) { return true; }
}

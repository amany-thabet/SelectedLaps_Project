package taskmanager.factory;

import taskmanager.model.AdminUser;
import taskmanager.model.User;

/** Concrete creator: its factory method returns an {@link AdminUser}. */
public class AdminCreator extends UserCreator {
    @Override
    protected User createUser(int id, String name) {
        return new AdminUser(id, name);
    }
}

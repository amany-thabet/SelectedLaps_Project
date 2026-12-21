package taskmanager.factory;

import taskmanager.model.DeveloperUser;
import taskmanager.model.User;

/** Concrete creator: its factory method returns an {@link DeveloperUser}. */
public class DeveloperCreator extends UserCreator {
    @Override
    protected User createUser(int id, String name) {
        return new DeveloperUser(id, name);
    }
}

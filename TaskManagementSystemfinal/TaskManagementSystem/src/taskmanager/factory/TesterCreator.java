package taskmanager.factory;

import taskmanager.model.TesterUser;
import taskmanager.model.User;

/** Concrete creator: its factory method returns an {@link TesterUser}. */
public class TesterCreator extends UserCreator {
    @Override
    protected User createUser(int id, String name) {
        return new TesterUser(id, name);
    }
}

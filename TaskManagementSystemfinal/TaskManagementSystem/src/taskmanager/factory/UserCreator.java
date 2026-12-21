package taskmanager.factory;

import taskmanager.model.User;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * FACTORY METHOD PATTERN - the abstract "Creator" for users.
 *
 * {@link #create} does the shared work (validation + unique id) and calls the
 * abstract factory method {@link #createUser}, which each role-specific
 * creator (Admin / Developer / Tester) implements.
 */
public abstract class UserCreator {

    /** Shared counter so every user gets a unique id. */
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    /** THE FACTORY METHOD: subclasses decide which concrete User to build. */
    protected abstract User createUser(int id, String name);

    /** Entry point used by clients: validates the name, generates an id, calls the factory method. */
    public final User create(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A user needs a name.");
        }
        return createUser(NEXT_ID.getAndIncrement(), name.trim());
    }
}

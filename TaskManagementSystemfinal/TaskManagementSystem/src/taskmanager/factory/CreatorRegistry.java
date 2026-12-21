package taskmanager.factory;

import taskmanager.model.Role;
import taskmanager.model.TaskType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Small helper that maps the user's choice (an enum value coming from the GUI)
 * to the right concrete creator. It lets the GUI stay free of
 * if/switch statements and of any knowledge about the concrete classes.
 */
public final class CreatorRegistry {

    private static final Map<TaskType, TaskCreator> TASK_CREATORS =
            new EnumMap<TaskType, TaskCreator>(TaskType.class);
    private static final Map<Role, UserCreator> USER_CREATORS =
            new EnumMap<Role, UserCreator>(Role.class);

    // Register every concrete creator once, when the class is loaded.
    static {
        TASK_CREATORS.put(TaskType.BUG, new BugTaskCreator());
        TASK_CREATORS.put(TaskType.FEATURE, new FeatureTaskCreator());
        TASK_CREATORS.put(TaskType.IMPROVEMENT, new ImprovementTaskCreator());

        USER_CREATORS.put(Role.ADMIN, new AdminCreator());
        USER_CREATORS.put(Role.DEVELOPER, new DeveloperCreator());
        USER_CREATORS.put(Role.TESTER, new TesterCreator());
    }

    private CreatorRegistry() { }   // utility class: no instances

    /** @return the creator that builds tasks of the given type. */
    public static TaskCreator forType(TaskType type) { return TASK_CREATORS.get(type); }

    /** @return the creator that builds users of the given role. */
    public static UserCreator forRole(Role role) { return USER_CREATORS.get(role); }
}

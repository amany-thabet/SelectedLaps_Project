package taskmanager.prototype;

import taskmanager.model.BugTask;
import taskmanager.model.FeatureTask;
import taskmanager.model.ImprovementTask;
import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PROTOTYPE PATTERN - the prototype registry ("prototype manager").
 *
 * It keeps a few ready-made, pre-configured task prototypes (templates).
 * To create a new task the application does not build one from scratch: it
 * looks up a template by name and CLONES it ({@link Task#clone()}), then only
 * changes what is different (title and deadline).
 *
 * The templates themselves are never added to the task list; they only serve
 * as models, so they use the id 0.
 */
public final class TaskTemplateRegistry {

    /** name -> prototype, in insertion order (so the GUI shows a stable list). */
    private static final Map<String, Task> TEMPLATES = new LinkedHashMap<String, Task>();

    // Register the prototypes once, when the class is loaded.
    static {
        TEMPLATES.put("Standard bug report", new BugTask(0, "Bug: describe the problem",
                "Steps to reproduce, expected result, actual result.",
                LocalDate.now(), Priority.HIGH, "Major"));
        TEMPLATES.put("Feature request", new FeatureTask(0, "Feature: describe the idea",
                "Who needs it and why.",
                LocalDate.now(), Priority.MEDIUM, "Medium"));
        TEMPLATES.put("Maintenance improvement", new ImprovementTask(0, "Improve: describe the area",
                "What should be cleaned up or made faster.",
                LocalDate.now(), Priority.LOW, "Code quality"));
    }

    private TaskTemplateRegistry() { }   // utility class: no instances

    /** @return the names of all available templates. */
    public static List<String> getTemplateNames() {
        return new ArrayList<String>(TEMPLATES.keySet());
    }

    /** @return the default title stored in the named template. */
    public static String getDefaultTitle(String templateName) {
        return find(templateName).getTitle();
    }

    /**
     * Creates a new task by cloning the named prototype.
     *
     * @param title    title of the new task
     * @param deadline deadline of the new task
     */
    public static Task createFromTemplate(String templateName, String title, LocalDate deadline) {
        Task copy = find(templateName).clone();   // the Prototype pattern at work
        copy.setTitle(title);
        copy.setDeadline(deadline);
        return copy;
    }

    private static Task find(String templateName) {
        Task prototype = TEMPLATES.get(templateName);
        if (prototype == null) {
            throw new IllegalArgumentException("Unknown template: " + templateName);
        }
        return prototype;
    }
}

package taskmanager.factory;

import taskmanager.model.BugTask;
import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.time.LocalDate;

/** Concrete creator: its factory method returns a {@link BugTask}. */
public class BugTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(int id, String title, String description,
                              LocalDate deadline, Priority priority, String extra) {
        return new BugTask(id, title, description, deadline, priority, extra);
    }
}

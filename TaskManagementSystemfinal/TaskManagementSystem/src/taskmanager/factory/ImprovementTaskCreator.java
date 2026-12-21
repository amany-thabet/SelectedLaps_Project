package taskmanager.factory;

import taskmanager.model.ImprovementTask;
import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.time.LocalDate;

/** Concrete creator: its factory method returns an {@link ImprovementTask}. */
public class ImprovementTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(int id, String title, String description,
                              LocalDate deadline, Priority priority, String extra) {
        return new ImprovementTask(id, title, description, deadline, priority, extra);
    }
}

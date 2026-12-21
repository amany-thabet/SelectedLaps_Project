package taskmanager.factory;

import taskmanager.model.FeatureTask;
import taskmanager.model.Priority;
import taskmanager.model.Task;

import java.time.LocalDate;

/** Concrete creator: its factory method returns a {@link FeatureTask}. */
public class FeatureTaskCreator extends TaskCreator {
    @Override
    protected Task createTask(int id, String title, String description,
                              LocalDate deadline, Priority priority, String extra) {
        return new FeatureTask(id, title, description, deadline, priority, extra);
    }
}

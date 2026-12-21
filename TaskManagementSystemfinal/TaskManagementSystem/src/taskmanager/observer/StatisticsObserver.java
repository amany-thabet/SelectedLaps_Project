package taskmanager.observer;

import taskmanager.model.Status;
import taskmanager.model.Task;
import taskmanager.singleton.TaskManager;

import java.util.List;

/**
 * Concrete Observer: recalculates task statistics after every event and hands
 * the resulting text to a {@link StatisticsView} (the GUI status bar).
 */
public class StatisticsObserver implements TaskObserver {

    /** Tiny callback interface so this class does not depend on Swing. */
    public interface StatisticsView {
        void showStatistics(String text);
    }

    private final StatisticsView view;

    public StatisticsObserver(StatisticsView view) {
        this.view = view;
    }

    @Override
    public void onTaskEvent(TaskEvent event) {
        refresh();
    }

    /** Computes the numbers and pushes them to the view. Can also be called manually. */
    public void refresh() {
        List<Task> tasks = TaskManager.getInstance().getTasks();
        int todo = 0, inProgress = 0, done = 0, overdue = 0;
        for (Task t : tasks) {
            if (t.getStatus() == Status.TODO) todo++;
            else if (t.getStatus() == Status.IN_PROGRESS) inProgress++;
            else done++;
            if (t.isOverdue()) overdue++;
        }
        view.showStatistics("Total: " + tasks.size() + "   |   To do: " + todo
                + "   |   In progress: " + inProgress + "   |   Done: " + done
                + "   |   Overdue: " + overdue);
    }
}

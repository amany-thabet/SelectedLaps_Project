package taskmanager.singleton;

import taskmanager.model.Status;
import taskmanager.model.Task;
import taskmanager.model.User;
import taskmanager.observer.EventType;
import taskmanager.observer.TaskEvent;
import taskmanager.observer.TaskObserver;
import taskmanager.proxy.TaskService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SINGLETON PATTERN - the single point through which all task and user data
 * is managed. Having one instance guarantees there is exactly one list of
 * tasks, so every part of the program always sees the same, up-to-date data.
 *
 * It is also the SUBJECT of the OBSERVER pattern: after every change it tells
 * all registered {@link TaskObserver}s what happened.
 *
 * It is also the REAL SUBJECT of the PROXY pattern: it implements
 * {@link TaskService} and does the real work, while the TaskServiceProxy in
 * front of it decides who is allowed to call it. (That is why there is no
 * permission code in this class.)
 */
public final class TaskManager implements TaskService {

    private final List<Task> tasks = new ArrayList<Task>();
    private final List<User> users = new ArrayList<User>();
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<TaskObserver>();

    /** Private constructor: nobody else can create an instance. */
    private TaskManager() { }

    /** Lazy, thread-safe creation (initialization-on-demand holder idiom). */
    private static final class Holder {
        private static final TaskManager INSTANCE = new TaskManager();
    }

    /** @return the single global instance. */
    public static TaskManager getInstance() { return Holder.INSTANCE; }

    // ------------------------------------------------------------------
    // Observer pattern: subject side
    // ------------------------------------------------------------------

    /** Registers an observer. */
    public void addObserver(TaskObserver observer) { observers.add(observer); }

    /** Unregisters an observer. */
    public void removeObserver(TaskObserver observer) { observers.remove(observer); }

    /** Sends an event to every registered observer. */
    private void fire(EventType type, Task task, String message) {
        TaskEvent event = new TaskEvent(type, task, message);
        for (TaskObserver o : observers) {
            o.onTaskEvent(event);
        }
    }

    // ------------------------------------------------------------------
    // Users
    // ------------------------------------------------------------------

    /** Adds a team member (created by a UserCreator). */
    public synchronized void addUser(User user) {
        users.add(user);
        fire(EventType.USER_ADDED, null, "User added: " + user);
    }

    /** @return a copy of the user list. */
    public synchronized List<User> getUsers() { return new ArrayList<User>(users); }

    // ------------------------------------------------------------------
    // Tasks (the TaskService operations)
    // ------------------------------------------------------------------

    /** @return a copy of the task list (callers cannot break our internal list). */
    public synchronized List<Task> getTasks() { return new ArrayList<Task>(tasks); }

    /** Adds a task at the end of the list. */
    @Override
    public synchronized void addTask(User actor, Task task) {
        tasks.add(task);
        fire(EventType.TASK_ADDED, task, actor.getName() + " created " + task);
    }

    /** Removes a task from the list. */
    @Override
    public synchronized void removeTask(User actor, Task task) {
        tasks.remove(task);
        fire(EventType.TASK_REMOVED, task, actor.getName() + " deleted " + task);
    }

    /** Assigns a task to a team member. */
    @Override
    public synchronized void assignTask(User actor, Task task, User assignee) {
        task.setAssignee(assignee);
        fire(EventType.TASK_ASSIGNED, task,
                task + " assigned to " + assignee.getName() + " by " + actor.getName());
    }

    /** Changes the status of a task. */
    @Override
    public synchronized void changeStatus(User actor, Task task, Status status) {
        task.setStatus(status);
        fire(EventType.STATUS_CHANGED, task, task + " is now " + status);
    }

    // ------------------------------------------------------------------
    // Deadlines
    // ------------------------------------------------------------------

    /**
     * Raises an event for every unfinished task that is overdue or due within
     * two days.
     *
     * @return how many alerts were raised
     */
    public synchronized int checkDeadlines() {
        int alerts = 0;
        LocalDate today = LocalDate.now();
        for (Task t : tasks) {
            if (t.getStatus() == Status.DONE) {
                continue;                       // finished tasks need no alert
            }
            long days = ChronoUnit.DAYS.between(today, t.getDeadline());
            if (days < 0) {
                fire(EventType.DEADLINE_ALERT, t,
                        "OVERDUE: " + t + " (" + (-days) + " day(s) late)");
                alerts++;
            } else if (days <= 2) {
                fire(EventType.DEADLINE_ALERT, t,
                        "DUE SOON: " + t + " (in " + days + " day(s))");
                alerts++;
            }
        }
        if (alerts == 0) {
            fire(EventType.DEADLINE_ALERT, null, "No upcoming or overdue deadlines.");
        }
        return alerts;
    }
}

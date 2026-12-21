package taskmanager.proxy;

import taskmanager.model.Status;
import taskmanager.model.Task;
import taskmanager.model.User;
import taskmanager.singleton.NotificationSystem;

/**
 * PROXY PATTERN - a PROTECTION PROXY.
 *
 * It stands in front of the real service (the TaskManager singleton). Every
 * call first goes through here: the proxy asks the acting user whether the
 * operation is allowed. If it is, the call is forwarded to the real service;
 * if not, nothing is changed, an "ACCESS DENIED" notification is sent and a
 * SecurityException is thrown.
 *
 * Thanks to this class the TaskManager contains NO permission code - it only
 * manages data - and the GUI cannot bypass the rules because it only holds
 * a reference to the proxy.
 */
public class TaskServiceProxy implements TaskService {

    private final TaskService realService;   // the real subject (TaskManager)

    public TaskServiceProxy(TaskService realService) {
        this.realService = realService;
    }

    @Override
    public void addTask(User actor, Task task) {
        if (!actor.canCreate(task.getType())) {
            deny(actor, "create " + task.getType() + " tasks");
        }
        realService.addTask(actor, task);               // allowed: forward to the real object
    }

    @Override
    public void removeTask(User actor, Task task) {
        if (!actor.canDelete()) {
            deny(actor, "delete tasks");
        }
        realService.removeTask(actor, task);
    }

    @Override
    public void assignTask(User actor, Task task, User assignee) {
        if (!actor.canAssign()) {
            deny(actor, "assign tasks");
        }
        realService.assignTask(actor, task, assignee);
    }

    @Override
    public void changeStatus(User actor, Task task, Status status) {
        if (!actor.canUpdateStatus(task)) {
            deny(actor, "change the status of " + task);
        }
        realService.changeStatus(actor, task, status);
    }

    /** Records the refused attempt and stops the call. Never returns normally. */
    private void deny(User actor, String action) {
        NotificationSystem.getInstance().send(
                "ACCESS DENIED: " + actor.getName() + " (" + actor.getRole() + ") tried to " + action);
        throw new SecurityException(actor.getRole() + " cannot " + action + ".");
    }
}

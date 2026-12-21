package taskmanager;

import taskmanager.factory.CreatorRegistry;
import taskmanager.model.*;
import taskmanager.observer.NotificationObserver;
import taskmanager.observer.TaskEvent;
import taskmanager.observer.TaskObserver;
import taskmanager.prototype.TaskTemplateRegistry;
import taskmanager.proxy.TaskService;
import taskmanager.proxy.TaskServiceProxy;
import taskmanager.singleton.NotificationSystem;
import taskmanager.singleton.TaskManager;

import java.time.LocalDate;

/**
 * Headless self-test (no GUI). It checks every pattern and prints PASS/FAIL.
 * Run it from NetBeans (right click > Run File).
 */
public class ConsoleDemo {

    private static int observerEvents = 0;   // counted by a tiny test observer

    public static void main(String[] args) {
        TaskManager tm = TaskManager.getInstance();
        tm.addObserver(new NotificationObserver());
        tm.addObserver(new TaskObserver() {
            @Override public void onTaskEvent(TaskEvent e) { observerEvents++; }
        });

        // ---- Singleton ----
        check(tm == TaskManager.getInstance(), "Singleton: TaskManager is one instance");
        check(NotificationSystem.getInstance() == NotificationSystem.getInstance(),
                "Singleton: NotificationSystem is one instance");

        // ---- Factory Method ----
        User admin = CreatorRegistry.forRole(Role.ADMIN).create("Sara");
        User dev = CreatorRegistry.forRole(Role.DEVELOPER).create("Ahmed");
        User tester = CreatorRegistry.forRole(Role.TESTER).create("Mona");
        check(admin instanceof AdminUser && dev instanceof DeveloperUser && tester instanceof TesterUser,
                "Factory Method: each role creator builds the right User subclass");

        LocalDate soon = LocalDate.now().plusDays(1);
        Task bug = CreatorRegistry.forType(TaskType.BUG).create("b", "", soon, Priority.HIGH, "Critical");
        Task feat = CreatorRegistry.forType(TaskType.FEATURE).create("f", "", soon.plusDays(5), Priority.LOW, "High");
        Task imp = CreatorRegistry.forType(TaskType.IMPROVEMENT).create("i", "", soon.plusDays(2), Priority.MEDIUM, "UI");
        check(bug instanceof BugTask && feat instanceof FeatureTask && imp instanceof ImprovementTask,
                "Factory Method: each type creator builds the right Task subclass");
        check(bug.getId() != feat.getId() && feat.getId() != imp.getId(), "Factory Method: ids are unique");
        check(throwsIllegalArgument(new Runnable() {
            public void run() { CreatorRegistry.forType(TaskType.BUG).create(" ", "", LocalDate.now(), Priority.LOW, ""); }
        }), "Factory Method: creator rejects an empty title");

        // ---- Observer ----
        tm.addUser(admin); tm.addUser(dev); tm.addUser(tester);
        int before = observerEvents;
        tm.addTask(admin, feat);                       // direct call on the real object
        check(observerEvents == before + 1, "Observer: observers are told when a task is added");
        check(!NotificationSystem.getInstance().getHistory().isEmpty(),
                "Observer + Singleton: events reached the NotificationSystem");

        // ---- Proxy (protection) ----
        final TaskService service = new TaskServiceProxy(tm);
        service.addTask(tester, bug);
        check(tm.getTasks().contains(bug), "Proxy: tester may create a BUG (call forwarded)");
        final Task imp2 = imp;
        final User testerF = tester, devF = dev, adminF = admin;
        final Task bugF = bug, featF = feat;
        int notificationsBefore = NotificationSystem.getInstance().getHistory().size();
        check(denied(new Runnable() { public void run() { service.addTask(testerF, imp2); } }),
                "Proxy: tester cannot create IMPROVEMENT");
        check(!tm.getTasks().contains(imp), "Proxy: the refused call did not reach the real object");
        check(NotificationSystem.getInstance().getHistory().size() > notificationsBefore,
                "Proxy: the refusal was reported to the NotificationSystem");
        check(denied(new Runnable() { public void run() { service.assignTask(devF, bugF, devF); } }),
                "Proxy: developer cannot assign");
        service.assignTask(admin, bug, dev);
        check(bug.getAssignee() == dev, "Proxy: admin may assign");
        service.changeStatus(dev, bug, Status.IN_PROGRESS);
        check(bug.getStatus() == Status.IN_PROGRESS, "Proxy: developer may update his own task");
        check(denied(new Runnable() { public void run() { service.changeStatus(devF, featF, Status.DONE); } }),
                "Proxy: developer cannot update a task assigned to nobody");
        check(denied(new Runnable() { public void run() { service.removeTask(devF, bugF); } }),
                "Proxy: developer cannot delete");
        service.removeTask(admin, bug);
        check(!tm.getTasks().contains(bug), "Proxy: admin may delete");

        // ---- Prototype ----
        Task original = CreatorRegistry.forType(TaskType.BUG).create("Crash on save", "desc", soon, Priority.HIGH, "Critical");
        original.setAssignee(dev);
        original.setStatus(Status.IN_PROGRESS);
        Task copy = original.clone();
        check(copy != original && copy instanceof BugTask, "Prototype: clone is a new BugTask object");
        check(copy.getId() != original.getId(), "Prototype: clone gets a new id");
        check(copy.getTitle().equals("Crash on save (copy)"), "Prototype: clone title ends with (copy)");
        check(copy.getStatus() == Status.TODO && copy.getAssignee() == null,
                "Prototype: clone starts as TODO and unassigned");
        check(copy.getDetails().equals(original.getDetails()) && copy.getPriority() == original.getPriority(),
                "Prototype: clone keeps type-specific data and priority");
        copy.setStatus(Status.DONE);
        check(original.getStatus() == Status.IN_PROGRESS, "Prototype: changing the copy does not change the original");

        Task fromTemplate = TaskTemplateRegistry.createFromTemplate("Standard bug report", "Login fails", soon);
        check(fromTemplate instanceof BugTask && fromTemplate.getTitle().equals("Login fails")
                        && fromTemplate.getDeadline().equals(soon) && fromTemplate.getId() > 0,
                "Prototype: template registry clones a template and customizes it");
        check(TaskTemplateRegistry.getDefaultTitle("Standard bug report").startsWith("Bug:"),
                "Prototype: the template itself was not changed by the clone");
        check(TaskTemplateRegistry.getTemplateNames().size() == 3, "Prototype: 3 templates registered");

        tm.checkDeadlines();
        System.out.println("\n--- Notification history ---");
        for (String line : NotificationSystem.getInstance().getHistory()) System.out.println(line);
        System.out.println("\nAll checks passed.");
    }

    /** @return true if the call was refused with a SecurityException. */
    private static boolean denied(Runnable r) {
        try { r.run(); return false; } catch (SecurityException e) { return true; }
    }

    private static boolean throwsIllegalArgument(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    private static void check(boolean ok, String message) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + message);
        if (!ok) System.exit(1);
    }
}

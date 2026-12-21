package taskmanager;

import taskmanager.factory.CreatorRegistry;
import taskmanager.model.Priority;
import taskmanager.model.Role;
import taskmanager.model.Task;
import taskmanager.model.TaskType;
import taskmanager.model.User;
import taskmanager.observer.NotificationObserver;
import taskmanager.singleton.TaskManager;
import taskmanager.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.time.LocalDate;

/** Entry point of the Task Management System. */
public class Main {

    public static void main(String[] args) {
        // The notification observer must be registered before any data is created,
        // so that even the demo data produces notifications.
        TaskManager.getInstance().addObserver(new NotificationObserver());
        seedDemoData();

        // Swing windows must be created on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // keep the default look and feel
                }
                new MainFrame().setVisible(true);
            }
        });
    }

    /** Creates a few users and tasks so the application is not empty at start-up. */
    private static void seedDemoData() {
        TaskManager tm = TaskManager.getInstance();

        // Factory Method: one creator per role
        User admin = CreatorRegistry.forRole(Role.ADMIN).create("Sara");
        User dev = CreatorRegistry.forRole(Role.DEVELOPER).create("Ahmed");
        User tester = CreatorRegistry.forRole(Role.TESTER).create("Mona");
        tm.addUser(admin);
        tm.addUser(dev);
        tm.addUser(tester);

        // Factory Method: one creator per task type
        Task t1 = CreatorRegistry.forType(TaskType.BUG).create("Login button not responding",
                "Happens on slow networks", LocalDate.now().minusDays(1), Priority.HIGH, "Critical");
        Task t2 = CreatorRegistry.forType(TaskType.FEATURE).create("Export report to PDF",
                "Users want PDF export", LocalDate.now().plusDays(2), Priority.MEDIUM, "High");
        Task t3 = CreatorRegistry.forType(TaskType.IMPROVEMENT).create("Speed up dashboard",
                "Cache heavy queries", LocalDate.now().plusDays(10), Priority.HIGH, "Dashboard");
        tm.addTask(admin, t1);
        tm.addTask(admin, t2);
        tm.addTask(admin, t3);
        tm.assignTask(admin, t1, dev);
        tm.assignTask(admin, t2, dev);
    }
}

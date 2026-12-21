package taskmanager.ui;

import taskmanager.factory.CreatorRegistry;
import taskmanager.model.Priority;
import taskmanager.model.Role;
import taskmanager.model.Status;
import taskmanager.model.Task;
import taskmanager.model.TaskType;
import taskmanager.model.User;
import taskmanager.observer.NotificationListener;
import taskmanager.observer.StatisticsObserver;
import taskmanager.observer.TaskEvent;
import taskmanager.observer.TaskObserver;
import taskmanager.prototype.TaskTemplateRegistry;
import taskmanager.proxy.TaskService;
import taskmanager.proxy.TaskServiceProxy;
import taskmanager.singleton.NotificationSystem;
import taskmanager.singleton.TaskManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * The main window of the application.
 *
 * Design patterns used here:
 *  - SINGLETON      : reads data from TaskManager.getInstance() and shows messages
 *                     from NotificationSystem.getInstance().
 *  - FACTORY METHOD : the dialogs ask CreatorRegistry for the right creator
 *                     instead of writing "new BugTask(...)" or "new AdminUser(...)".
 *  - OBSERVER       : this class is a TaskObserver (redraws the table when tasks
 *                     change), listens to the NotificationSystem and owns a
 *                     StatisticsObserver for the status bar.
 *  - PROTOTYPE      : "From Template" and "Duplicate" create tasks by cloning.
 *  - PROXY          : every change goes through a TaskServiceProxy, never straight
 *                     to the TaskManager, so permissions are always enforced.
 */
public class MainFrame extends JFrame implements TaskObserver {

    // ---- Singletons (read access + notifications) ----
    private final TaskManager manager = TaskManager.getInstance();
    private final NotificationSystem notifier = NotificationSystem.getInstance();

    // ---- Proxy: all write operations go through it ----
    private final TaskService service = new TaskServiceProxy(manager);

    // ---- Swing components ----
    private final JComboBox<User> actingAs = new JComboBox<User>();
    private final TaskTableModel tableModel = new TaskTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextArea notificationArea = new JTextArea();
    private final JLabel statsLabel = new JLabel(" ");

    public MainFrame() {
        super("Task Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        registerObservers();
        refresh();
    }

    // =====================================================================
    // Observer wiring
    // =====================================================================

    private void registerObservers() {
        // 1) this window is an observer of the TaskManager
        manager.addObserver(this);

        // 2) a statistics observer that updates the status bar
        final StatisticsObserver stats = new StatisticsObserver(new StatisticsObserver.StatisticsView() {
            @Override
            public void showStatistics(final String text) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override public void run() { statsLabel.setText(text); }
                });
            }
        });
        manager.addObserver(stats);
        stats.refresh();

        // 3) the notification panel listens to the NotificationSystem singleton
        for (String old : notifier.getHistory()) {
            notificationArea.append(old + "\n");       // show what was sent before the window opened
        }
        notifier.addListener(new NotificationListener() {
            @Override
            public void onNotification(final String message) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override public void run() {
                        notificationArea.append(message + "\n");
                        notificationArea.setCaretPosition(notificationArea.getDocument().getLength());
                    }
                });
            }
        });
    }

    /** Observer callback: something changed in the TaskManager, redraw the table. */
    @Override
    public void onTaskEvent(TaskEvent event) {
        // Swing components must only be touched on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override public void run() { refresh(); }
        });
    }

    // =====================================================================
    // Layout
    // =====================================================================

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(new JLabel("Acting as:"));
        actingAs.setPreferredSize(new Dimension(200, 28));
        bar.add(actingAs);
        bar.add(button("Add User", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onAddUser(); }
        }));
        bar.add(Box.createHorizontalStrut(20));
        bar.add(button("New Task", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onNewTask(); }
        }));
        bar.add(button("From Template", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onFromTemplate(); }
        }));
        bar.add(button("Duplicate", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onDuplicate(); }
        }));
        bar.add(Box.createHorizontalStrut(20));
        bar.add(button("Assign", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onAssign(); }
        }));
        bar.add(button("Change Status", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onChangeStatus(); }
        }));
        bar.add(button("Delete", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { onDelete(); }
        }));
        bar.add(Box.createHorizontalStrut(20));
        bar.add(button("Check Deadlines", new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { manager.checkDeadlines(); }
        }));
        return bar;
    }

    private JPanel buildCenter() {
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);          // click a column header to sort
        int[] widths = {40, 105, 220, 75, 90, 95, 80, 170};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        // colour rows: overdue = red, done = green
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                // the table may be sorted: convert the screen row to the model row
                Task task = tableModel.getTask(t.convertRowIndexToModel(row));
                if (!sel) {
                    if (task.getStatus() == Status.DONE)  c.setForeground(new Color(0x2E7D32));
                    else if (task.isOverdue())            c.setForeground(new Color(0xC62828));
                    else                                  c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        notificationArea.setEditable(false);
        notificationArea.setLineWrap(true);
        notificationArea.setWrapStyleWord(true);
        JScrollPane notes = new JScrollPane(notificationArea);
        notes.setBorder(BorderFactory.createTitledBorder("Notifications"));
        notes.setPreferredSize(new Dimension(300, 0));

        JScrollPane tasks = new JScrollPane(table);
        tasks.setBorder(BorderFactory.createTitledBorder("Tasks (click a column header to sort)"));

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        center.add(tasks, BorderLayout.CENTER);
        center.add(notes, BorderLayout.EAST);
        return center;
    }

    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        p.add(statsLabel);
        return p;
    }

    private JButton button(String text, ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Reloads users and tasks from the TaskManager, keeping the selection. */
    private void refresh() {
        // users combo box
        User selectedUser = (User) actingAs.getSelectedItem();
        actingAs.removeAllItems();
        for (User u : manager.getUsers()) actingAs.addItem(u);
        if (selectedUser != null) actingAs.setSelectedItem(selectedUser);

        // task table: remember the selected task, reload, select it again
        Task selectedTask = selectedTaskOrNull();
        tableModel.setTasks(manager.getTasks());
        if (selectedTask != null) {
            int modelRow = tableModel.indexOf(selectedTask);
            if (modelRow >= 0) {
                int viewRow = table.convertRowIndexToView(modelRow);
                table.setRowSelectionInterval(viewRow, viewRow);
            }
        }
    }

    private User currentUser() {
        User u = (User) actingAs.getSelectedItem();
        if (u == null) error("Add a user first.");
        return u;
    }

    private Task selectedTaskOrNull() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);   // the table can be sorted
        return (modelRow < tableModel.getRowCount()) ? tableModel.getTask(modelRow) : null;
    }

    private Task selectedTask() {
        Task t = selectedTaskOrNull();
        if (t == null) error("Select a task first.");
        return t;
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Notice", JOptionPane.WARNING_MESSAGE);
    }

    /** Runs an action; a refusal from the Proxy is shown to the user as a dialog. */
    private void run(Runnable action) {
        try {
            action.run();
        } catch (SecurityException ex) {
            error(ex.getMessage());
        }
    }

    // =====================================================================
    // Button actions
    // =====================================================================

    private void onAddUser() {
        JTextField name = new JTextField(15);
        JComboBox<Role> role = new JComboBox<Role>(Role.values());
        JPanel p = form("Name:", name, "Role:", role);
        if (JOptionPane.showConfirmDialog(this, p, "Add User",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            // Factory Method: the role chooses the creator, the creator builds the right subclass
            User user = CreatorRegistry.forRole((Role) role.getSelectedItem()).create(name.getText());
            manager.addUser(user);
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void onNewTask() {
        final User actor = currentUser();
        if (actor == null) return;

        final JComboBox<TaskType> type = new JComboBox<TaskType>(TaskType.values());
        JTextField title = new JTextField(20);
        JTextField desc = new JTextField(20);
        JTextField deadline = new JTextField(LocalDate.now().plusDays(7).toString());
        JComboBox<Priority> priority = new JComboBox<Priority>(Priority.values());
        priority.setSelectedItem(Priority.MEDIUM);
        final JLabel extraLabel = new JLabel("Severity:");
        JTextField extra = new JTextField(20);
        // the last field changes its meaning with the chosen task type
        type.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                switch ((TaskType) type.getSelectedItem()) {
                    case BUG:         extraLabel.setText("Severity:"); break;
                    case FEATURE:     extraLabel.setText("Business value:"); break;
                    default:          extraLabel.setText("Target area:"); break;
                }
            }
        });

        JPanel p = form("Type:", type, "Title:", title, "Description:", desc,
                "Deadline (yyyy-MM-dd):", deadline, "Priority:", priority, extraLabel, extra);
        if (JOptionPane.showConfirmDialog(this, p, "New Task",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        LocalDate date = parseDate(deadline.getText());
        if (date == null) return;

        try {
            // Factory Method: the chosen type decides which creator (and so which Task class) is used
            final Task task = CreatorRegistry.forType((TaskType) type.getSelectedItem()).create(
                    title.getText(), desc.getText().trim(), date,
                    (Priority) priority.getSelectedItem(),
                    extra.getText().trim().isEmpty() ? "-" : extra.getText().trim());
            run(new Runnable() {
                @Override public void run() { service.addTask(actor, task); }   // through the Proxy
            });
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    /** Prototype pattern: create a task by cloning a ready-made template. */
    private void onFromTemplate() {
        final User actor = currentUser();
        if (actor == null) return;

        final JComboBox<String> templates = new JComboBox<String>(
                TaskTemplateRegistry.getTemplateNames().toArray(new String[0]));
        final JTextField title = new JTextField(
                TaskTemplateRegistry.getDefaultTitle((String) templates.getSelectedItem()), 20);
        JTextField deadline = new JTextField(LocalDate.now().plusDays(7).toString());
        // when another template is chosen, show its default title
        templates.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                title.setText(TaskTemplateRegistry.getDefaultTitle((String) templates.getSelectedItem()));
            }
        });

        JPanel p = form("Template:", templates, "Title:", title, "Deadline (yyyy-MM-dd):", deadline);
        if (JOptionPane.showConfirmDialog(this, p, "New Task from Template",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;

        LocalDate date = parseDate(deadline.getText());
        if (date == null) return;

        final Task task = TaskTemplateRegistry.createFromTemplate(
                (String) templates.getSelectedItem(), title.getText().trim(), date);
        run(new Runnable() {
            @Override public void run() { service.addTask(actor, task); }
        });
    }

    /** Prototype pattern: duplicate the selected task by cloning it. */
    private void onDuplicate() {
        final User actor = currentUser();
        final Task original = selectedTask();
        if (actor == null || original == null) return;
        final Task copy = original.clone();      // new id, "(copy)" title, TODO, unassigned
        run(new Runnable() {
            @Override public void run() { service.addTask(actor, copy); }
        });
    }

    private void onAssign() {
        final User actor = currentUser();
        final Task task = selectedTask();
        if (actor == null || task == null) return;
        List<User> users = manager.getUsers();
        final User target = (User) JOptionPane.showInputDialog(this, "Assign to:", "Assign Task",
                JOptionPane.PLAIN_MESSAGE, null, users.toArray(), users.get(0));
        if (target != null) {
            run(new Runnable() {
                @Override public void run() { service.assignTask(actor, task, target); }
            });
        }
    }

    private void onChangeStatus() {
        final User actor = currentUser();
        final Task task = selectedTask();
        if (actor == null || task == null) return;
        final Status s = (Status) JOptionPane.showInputDialog(this, "New status:", "Change Status",
                JOptionPane.PLAIN_MESSAGE, null, Status.values(), task.getStatus());
        if (s != null) {
            run(new Runnable() {
                @Override public void run() { service.changeStatus(actor, task, s); }
            });
        }
    }

    private void onDelete() {
        final User actor = currentUser();
        final Task task = selectedTask();
        if (actor == null || task == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete " + task + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            run(new Runnable() {
                @Override public void run() { service.removeTask(actor, task); }
            });
        }
    }

    /** @return the parsed date, or null (after showing an error) if the text is invalid. */
    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException ex) {
            error("Deadline must look like 2026-12-31.");
            return null;
        }
    }

    /** Builds a two-column "label : field" panel for the dialogs. */
    private JPanel form(Object... labelAndField) {
        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int i = 0; i < labelAndField.length; i += 2) {
            Object label = labelAndField[i];
            p.add(label instanceof JLabel ? (JLabel) label : new JLabel((String) label));
            p.add((Component) labelAndField[i + 1]);
        }
        return p;
    }

    // =====================================================================
    // Table model
    // =====================================================================

    /** Feeds the JTable with the list of tasks. */
    private static class TaskTableModel extends AbstractTableModel {
        private static final String[] COLUMNS =
                {"ID", "Type", "Title", "Priority", "Deadline", "Status", "Assignee", "Details"};
        /** Column classes let the table sort numbers, dates and enums correctly. */
        private static final Class<?>[] TYPES = {Integer.class, TaskType.class, String.class,
                Priority.class, LocalDate.class, Status.class, String.class, String.class};
        private List<Task> tasks = java.util.Collections.emptyList();

        void setTasks(List<Task> newTasks) { tasks = newTasks; fireTableDataChanged(); }
        Task getTask(int row) { return tasks.get(row); }
        int indexOf(Task t) { return tasks.indexOf(t); }

        @Override public int getRowCount() { return tasks.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }
        @Override public Class<?> getColumnClass(int c) { return TYPES[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Task t = tasks.get(row);
            switch (col) {
                case 0:  return t.getId();
                case 1:  return t.getType();
                case 2:  return t.getTitle();
                case 3:  return t.getPriority();
                case 4:  return t.getDeadline();
                case 5:  return t.getStatus();
                case 6:  return t.getAssignee() == null ? "-" : t.getAssignee().getName();
                default: return t.getDetails();
            }
        }
    }
}

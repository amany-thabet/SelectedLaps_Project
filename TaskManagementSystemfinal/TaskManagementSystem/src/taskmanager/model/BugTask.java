package taskmanager.model;

import java.time.LocalDate;

/** Concrete product: a defect that must be fixed. Extra detail = severity. */
public class BugTask extends Task {
    private final String severity;   // e.g. Critical, Major, Minor

    public BugTask(int id, String title, String description,
                   LocalDate deadline, Priority priority, String severity) {
        super(id, title, description, deadline, priority);
        this.severity = severity;
    }

    @Override public TaskType getType() { return TaskType.BUG; }
    @Override public String getDetails() { return "Severity: " + severity; }
}

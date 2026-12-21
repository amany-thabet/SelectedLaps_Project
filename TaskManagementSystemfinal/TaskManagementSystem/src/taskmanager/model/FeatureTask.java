package taskmanager.model;

import java.time.LocalDate;

/** Concrete product: a new capability to build. Extra detail = business value. */
public class FeatureTask extends Task {
    private final String businessValue;   // e.g. High, Medium, Low

    public FeatureTask(int id, String title, String description,
                       LocalDate deadline, Priority priority, String businessValue) {
        super(id, title, description, deadline, priority);
        this.businessValue = businessValue;
    }

    @Override public TaskType getType() { return TaskType.FEATURE; }
    @Override public String getDetails() { return "Business value: " + businessValue; }
}

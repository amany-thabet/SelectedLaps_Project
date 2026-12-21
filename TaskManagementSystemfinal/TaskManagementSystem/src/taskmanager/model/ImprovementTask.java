package taskmanager.model;

import java.time.LocalDate;

/** Concrete product: an enhancement of something that already exists. Extra detail = target area. */
public class ImprovementTask extends Task {
    private final String targetArea;   // e.g. Performance, UI, Security

    public ImprovementTask(int id, String title, String description,
                           LocalDate deadline, Priority priority, String targetArea) {
        super(id, title, description, deadline, priority);
        this.targetArea = targetArea;
    }

    @Override public TaskType getType() { return TaskType.IMPROVEMENT; }
    @Override public String getDetails() { return "Target area: " + targetArea; }
}

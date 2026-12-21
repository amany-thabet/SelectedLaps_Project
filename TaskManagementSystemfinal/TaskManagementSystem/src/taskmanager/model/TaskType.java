package taskmanager.model;

/**
 * The kinds of tasks the system supports.
 * The user picks one of these in the GUI, and the matching
 * Factory Method creator (see package taskmanager.factory) builds the object.
 */
public enum TaskType { BUG, FEATURE, IMPROVEMENT }

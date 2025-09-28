package com.example.astronaut;

import java.time.LocalTime;
import java.util.UUID;

public class Task implements Comparable<Task> {
    private final String id;
    private String description;
    private LocalTime start;
    private LocalTime end;
    private Priority priority;
    private boolean completed;

    public Task(String id, String description, LocalTime start, LocalTime end, Priority priority) {
        this.id = id;
        this.description = description;
        this.start = start;
        this.end = end;
        this.priority = priority;
        this.completed = false;
    }

    public String getId() { return id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalTime getStart() { return start; }
    public void setStart(LocalTime start) { this.start = start; }
    public LocalTime getEnd() { return end; }
    public void setEnd(LocalTime end) { this.end = end; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    @Override
    public int compareTo(Task o) {
        return this.start.compareTo(o.start);
    }

    @Override
    public String toString() {
        return String.format("%s - %s: %s [%s]%s", start, end, description, priority, completed ? " (done)" : "");
    }
}
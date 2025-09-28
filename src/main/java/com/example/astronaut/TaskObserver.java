package com.example.astronaut;

public interface TaskObserver {
    void onConflict(Task existing, Task incoming);
    void onTaskAdded(Task task);
    void onTaskUpdated(Task task);
    void onTaskRemoved(String taskId);
}
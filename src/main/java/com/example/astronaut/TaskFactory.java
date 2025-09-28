package com.example.astronaut;

import java.time.LocalTime;
import java.util.UUID;

public class TaskFactory {
    public static Task create(String description, LocalTime start, LocalTime end, Priority priority) {
        String id = UUID.randomUUID().toString();
        return new Task(id, description, start, end, priority);
    }
}
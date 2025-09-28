package com.example.astronaut;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

public class ScheduleManager {
    private static final Logger logger = LoggerFactory.getLogger(ScheduleManager.class);
    private static ScheduleManager instance;
    private final List<Task> tasks = new ArrayList<>();
    private final List<TaskObserver> observers = new CopyOnWriteArrayList<>();
    private final ObjectMapper mapper = new ObjectMapper();
    private final File storage = new File("data/tasks.json");

    private ScheduleManager() {
        load();
    }

    public static synchronized ScheduleManager getInstance() {
        if (instance == null) instance = new ScheduleManager();
        return instance;
    }

    public synchronized void addObserver(TaskObserver o) { observers.add(o); }
    public synchronized void removeObserver(TaskObserver o) { observers.remove(o); }

    public synchronized Optional<String> addTask(Task t) {
        Optional<Task> conflict = tasks.stream().filter(existing -> overlaps(existing, t)).findFirst();
        if (conflict.isPresent()) {
            logger.warn("Conflict detected between {} and {}", conflict.get().getDescription(), t.getDescription());
            observers.forEach(o -> o.onConflict(conflict.get(), t));
            return Optional.of(conflict.get().getDescription());
        }
        tasks.add(t);
        tasks.sort(Comparator.naturalOrder());
        save();
        observers.forEach(o -> o.onTaskAdded(t));
        logger.info("Task added: {}", t.getDescription());
        return Optional.empty();
    }

    public synchronized boolean removeTask(String id) {
        Optional<Task> opt = tasks.stream().filter(x -> x.getId().equals(id)).findFirst();
        if (opt.isPresent()) {
            tasks.remove(opt.get());
            save();
            observers.forEach(o -> o.onTaskRemoved(id));
            logger.info("Task removed: {}", id);
            return true;
        }
        return false;
    }

    public synchronized boolean editTask(String id, String description, LocalTime start, LocalTime end, Priority priority) {
        Optional<Task> opt = tasks.stream().filter(x -> x.getId().equals(id)).findFirst();
        if (opt.isEmpty()) return false;
        Task t = opt.get();
        Task temp = new Task(t.getId(), description, start, end, priority);
        // check conflict excluding itself
        Optional<Task> conflict = tasks.stream().filter(x -> !x.getId().equals(id) && overlaps(x, temp)).findFirst();
        if (conflict.isPresent()) {
            observers.forEach(o -> o.onConflict(conflict.get(), temp));
            return false;
        }
        t.setDescription(description);
        t.setStart(start);
        t.setEnd(end);
        t.setPriority(priority);
        save();
        observers.forEach(o -> o.onTaskUpdated(t));
        logger.info("Task updated: {}", id);
        return true;
    }

    public synchronized boolean markCompleted(String id) {
        Optional<Task> opt = tasks.stream().filter(x -> x.getId().equals(id)).findFirst();
        if (opt.isEmpty()) return false;
        Task t = opt.get();
        t.setCompleted(true);
        save();
        observers.forEach(o -> o.onTaskUpdated(t));
        return true;
    }

    public synchronized List<Task> getAllTasks() {
        return tasks.stream().sorted().collect(Collectors.toList());
    }

    public synchronized List<Task> getByPriority(Priority p) {
        return tasks.stream().filter(t -> t.getPriority() == p).sorted().collect(Collectors.toList());
    }

    private boolean overlaps(Task a, Task b) {
        return !(a.getEnd().compareTo(b.getStart()) <= 0 || a.getStart().compareTo(b.getEnd()) >= 0);
    }

    private void save() {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(storage, tasks);
        } catch (IOException e) {
            logger.error("Failed to save tasks", e);
        }
    }

    private void load() {
        try {
            if (!storage.exists()) {
                storage.getParentFile().mkdirs();
                storage.createNewFile();
                mapper.writerWithDefaultPrettyPrinter().writeValue(storage, new ArrayList<Task>());
            } else {
                List<Task> loaded = mapper.readValue(storage, new TypeReference<List<Task>>(){});
                tasks.clear();
                tasks.addAll(loaded);
                tasks.sort(Comparator.naturalOrder());
            }
        } catch (IOException e) {
            logger.error("Failed to load tasks", e);
        }
    }
}
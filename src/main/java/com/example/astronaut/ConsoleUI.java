package com.example.astronaut;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI implements TaskObserver {
    private final ScheduleManager manager = ScheduleManager.getInstance();
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI() {
        manager.addObserver(this);
    }

    public void run() {
        System.out.println("=== Astronaut Daily Schedule Organizer ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": handleAdd(); break;
                case "2": handleRemove(); break;
                case "3": handleViewAll(); break;
                case "4": handleEdit(); break;
                case "5": handleMarkCompleted(); break;
                case "6": handleViewByPriority(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option."); break;
            }
        }
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1) Add Task");
        System.out.println("2) Remove Task");
        System.out.println("3) View All Tasks");
        System.out.println("4) Edit Task");
        System.out.println("5) Mark Task Completed");
        System.out.println("6) View By Priority");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }

    private void handleAdd() {
        try {
            System.out.print("Description: "); String desc = scanner.nextLine();
            System.out.print("Start (HH:mm): "); String sStart = scanner.nextLine();
            System.out.print("End (HH:mm): "); String sEnd = scanner.nextLine();
            System.out.print("Priority (HIGH/MEDIUM/LOW): "); String pr = scanner.nextLine();
            LocalTime start = LocalTime.parse(sStart);
            LocalTime end = LocalTime.parse(sEnd);
            if (!start.isBefore(end)) { System.out.println("Error: start must be before end."); return; }
            Task t = TaskFactory.create(desc, start, end, Priority.fromString(pr));
            Optional<String> conflict = manager.addTask(t);
            if (conflict.isPresent()) {
                System.out.println("Error: Task conflicts with existing task \"" + conflict.get() + "\".");
            } else {
                System.out.println("Task added successfully.");
            }
        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid time format. Use HH:mm.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleRemove() {
        System.out.print("Task ID to remove: ");
        String id = scanner.nextLine();
        boolean ok = manager.removeTask(id);
        if (ok) System.out.println("Task removed successfully.");
        else System.out.println("Error: Task not found.");
    }

    private void handleViewAll() {
        List<Task> tasks = manager.getAllTasks();
        if (tasks.isEmpty()) { System.out.println("No tasks scheduled for the day."); return; }
        tasks.forEach(t -> System.out.println(t.getStart() + " - " + t.getEnd() + ": " + t.getDescription() + " [" + t.getPriority() + "]" + (t.isCompleted() ? " (done)" : "" ) + " (id:"+t.getId()+")"));
    }

    private void handleEdit() {
        System.out.print("Task ID to edit: "); String id = scanner.nextLine();
        System.out.print("New description: "); String desc = scanner.nextLine();
        System.out.print("New start (HH:mm): "); String sStart = scanner.nextLine();
        System.out.print("New end (HH:mm): "); String sEnd = scanner.nextLine();
        System.out.print("New priority (HIGH/MEDIUM/LOW): "); String pr = scanner.nextLine();
        try {
            LocalTime start = LocalTime.parse(sStart);
            LocalTime end = LocalTime.parse(sEnd);
            boolean ok = manager.editTask(id, desc, start, end, Priority.fromString(pr));
            if (ok) System.out.println("Task updated successfully.");
            else System.out.println("Error: conflict or task not found.");
        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid time format. Use HH:mm.");
        }
    }

    private void handleMarkCompleted() {
        System.out.print("Task ID to mark completed: ");
        String id = scanner.nextLine();
        boolean ok = manager.markCompleted(id);
        if (ok) System.out.println("Task marked completed.");
        else System.out.println("Error: Task not found.");
    }

    private void handleViewByPriority() {
        System.out.print("Priority (HIGH/MEDIUM/LOW): "); String pr = scanner.nextLine();
        List<Task> tasks = manager.getByPriority(Priority.fromString(pr));
        if (tasks.isEmpty()) { System.out.println("No tasks for that priority."); return; }
        tasks.forEach(t -> System.out.println(t.getStart() + " - " + t.getEnd() + ": " + t.getDescription() + " [" + t.getPriority() + "]" + (t.isCompleted() ? " (done)" : "" ) + " (id:"+t.getId()+")"));
    }

    @Override
    public void onConflict(Task existing, Task incoming) {
        System.out.println("Observer: Conflict detected between \"" + incoming.getDescription() + "\" and existing task \"" + existing.getDescription() + "\"");
    }

    @Override
    public void onTaskAdded(Task task) {
        System.out.println("Observer: Task added -> " + task.getDescription());
    }

    @Override
    public void onTaskUpdated(Task task) {
        System.out.println("Observer: Task updated -> " + task.getDescription());
    }

    @Override
    public void onTaskRemoved(String taskId) {
        System.out.println("Observer: Task removed -> " + taskId);
    }
}
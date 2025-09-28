package com.example.astronaut;

import org.junit.jupiter.api.*;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class ScheduleManagerTest {
    @BeforeEach
    public void clear() {
        // create fresh instance by reflection (simple hack: use singleton and remove tasks)
        ScheduleManager mgr = ScheduleManager.getInstance();
        mgr.getAllTasks().forEach(t -> mgr.removeTask(t.getId()));
    }

    @Test
    public void testAddAndConflict() {
        ScheduleManager mgr = ScheduleManager.getInstance();
        Task t1 = TaskFactory.create("A", LocalTime.of(9,0), LocalTime.of(10,0), Priority.HIGH);
        assertTrue(mgr.addTask(t1).isEmpty());
        Task t2 = TaskFactory.create("B", LocalTime.of(9,30), LocalTime.of(10,30), Priority.MEDIUM);
        assertTrue(mgr.addTask(t2).isPresent());
    }

    @Test
    public void testEditConflict() {
        ScheduleManager mgr = ScheduleManager.getInstance();
        Task t1 = TaskFactory.create("X", LocalTime.of(7,0), LocalTime.of(8,0), Priority.LOW);
        mgr.addTask(t1);
        Task t2 = TaskFactory.create("Y", LocalTime.of(8,0), LocalTime.of(9,0), Priority.MEDIUM);
        mgr.addTask(t2);
        // try to edit Y to overlap with X
        boolean ok = mgr.editTask(t2.getId(), "Y edited", LocalTime.of(7,30), LocalTime.of(8,30), Priority.MEDIUM);
        assertFalse(ok);
    }
}
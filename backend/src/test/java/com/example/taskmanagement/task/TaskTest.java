package com.example.taskmanagement.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TaskTest {
    @Test
    void onCreate_populatesBothTimestampsWithSameValue() {
        Task task = new Task();

        task.onCreate();

        assertNotNull(task.getCreatedDate());
        assertNotNull(task.getLastUpdatedDate());
        assertEquals(task.getCreatedDate(), task.getLastUpdatedDate());
    }

    @Test
    void onUpdate_refreshesLastUpdatedDateWithoutChangingCreatedDate() throws Exception {
        Task task = new Task();
        LocalDateTime createdDate = LocalDateTime.of(2020, 1, 1, 10, 0);
        LocalDateTime previousUpdate = LocalDateTime.of(2020, 1, 2, 10, 0);
        setField(task, "createdDate", createdDate);
        setField(task, "lastUpdatedDate", previousUpdate);

        task.onUpdate();

        assertEquals(createdDate, task.getCreatedDate());
        assertNotNull(task.getLastUpdatedDate());
        assertTrue(task.getLastUpdatedDate().isAfter(previousUpdate));
    }

    @Test
    void gettersAndSettersExposeTaskState() {
        Task task = new Task();
        LocalDate dueDate = LocalDate.of(2026, 8, 20);

        task.setId(5L);
        task.setTitle("Task title");
        task.setDescription("Task description");
        task.setPriority(Priority.HIGH);
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setDueDate(dueDate);

        assertEquals(5L, task.getId());
        assertEquals("Task title", task.getTitle());
        assertEquals("Task description", task.getDescription());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(dueDate, task.getDueDate());
    }

    private static void setField(Task task, String fieldName, Object value) throws Exception {
        Field field = Task.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(task, value);
    }
}

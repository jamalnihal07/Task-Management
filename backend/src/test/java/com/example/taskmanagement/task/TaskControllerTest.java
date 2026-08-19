package com.example.taskmanagement.task;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 8, 20);

    @Mock
    private TaskService taskService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TaskController(taskService)).build();
    }

    @Test
    void create_returnsCreatedResponse() throws Exception {
        when(taskService.create(any(TaskRequest.class))).thenReturn(taskResponse(1L, "Draft project plan", TaskStatus.PENDING, Priority.HIGH));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Draft project plan",
                                  "description": "Plan milestones",
                                  "priority": "HIGH",
                                  "status": "PENDING",
                                  "dueDate": "2026-08-20"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Draft project plan"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(taskService).create(new TaskRequest("Draft project plan", "Plan milestones", Priority.HIGH, TaskStatus.PENDING, DUE_DATE));
    }

    @Test
    void findAll_passesQueryParametersToService() throws Exception {
        when(taskService.findAll(TaskStatus.PENDING, Priority.HIGH))
                .thenReturn(List.of(taskResponse(2L, "Task A", TaskStatus.PENDING, Priority.HIGH)));

        mockMvc.perform(get("/api/tasks")
                        .param("status", "PENDING")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].title").value("Task A"));

        verify(taskService).findAll(TaskStatus.PENDING, Priority.HIGH);
    }

    @Test
    void findById_returnsTaskFromService() throws Exception {
        when(taskService.findById(9L)).thenReturn(taskResponse(9L, "Task Detail", TaskStatus.IN_PROGRESS, Priority.MEDIUM));

        mockMvc.perform(get("/api/tasks/{id}", 9L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.title").value("Task Detail"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(taskService).findById(9L);
    }

    @Test
    void update_returnsUpdatedTask() throws Exception {
        when(taskService.update(eq(11L), any(TaskRequest.class)))
                .thenReturn(taskResponse(11L, "Updated task", TaskStatus.IN_PROGRESS, Priority.MEDIUM));

        mockMvc.perform(put("/api/tasks/{id}", 11L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated task",
                                  "description": "Updated description",
                                  "priority": "MEDIUM",
                                  "status": "IN_PROGRESS",
                                  "dueDate": "2026-08-20"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.title").value("Updated task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(taskService).update(11L, new TaskRequest("Updated task", "Updated description", Priority.MEDIUM, TaskStatus.IN_PROGRESS, DUE_DATE));
    }

    @Test
    void markCompleted_returnsCompletedTask() throws Exception {
        when(taskService.markCompleted(13L)).thenReturn(taskResponse(13L, "Done", TaskStatus.COMPLETED, Priority.LOW));

        mockMvc.perform(patch("/api/tasks/{id}/complete", 13L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(13))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(taskService).markCompleted(13L);
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        doNothing().when(taskService).delete(14L);

        mockMvc.perform(delete("/api/tasks/{id}", 14L))
                .andExpect(status().isNoContent());

        verify(taskService).delete(14L);
    }

    private static TaskResponse taskResponse(Long id, String title, TaskStatus status, Priority priority) {
        return new TaskResponse(
                id,
                title,
                "Description for " + title,
                priority,
                status,
                DUE_DATE,
                LocalDateTime.of(2026, 8, 10, 10, 0),
                LocalDateTime.of(2026, 8, 10, 10, 0)
        );
    }
}

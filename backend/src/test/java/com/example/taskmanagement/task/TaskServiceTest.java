package com.example.taskmanagement.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {
    private static final LocalDate DUE_DATE = LocalDate.of(2026, 8, 20);

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Captor
    private ArgumentCaptor<Task> taskCaptor;

    @Test
    void create_trimsTitleAndReturnsSavedTask() {
        TaskRequest request = new TaskRequest("  Draft project plan  ", "Outline milestones", Priority.HIGH, TaskStatus.PENDING, DUE_DATE);
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.onCreate();
            task.setId(99L);
            return task;
        });

        TaskResponse response = taskService.create(request);

        verify(taskRepository).save(taskCaptor.capture());
        Task savedTask = taskCaptor.getValue();
        assertEquals("Draft project plan", savedTask.getTitle());
        assertEquals("Outline milestones", savedTask.getDescription());
        assertEquals(Priority.HIGH, savedTask.getPriority());
        assertEquals(TaskStatus.PENDING, savedTask.getStatus());
        assertEquals(DUE_DATE, savedTask.getDueDate());
        assertEquals(99L, response.id());
        assertEquals("Draft project plan", response.title());
        assertEquals(savedTask.getCreatedDate(), response.createdDate());
        assertEquals(savedTask.getLastUpdatedDate(), response.lastUpdatedDate());
        verifyNoMoreInteractions(taskRepository);
    }

    @Test
    void findAll_withoutFiltersUsesFindAll() {
        Task firstTask = task(1L, "Task A", TaskStatus.PENDING, Priority.LOW);
        Task secondTask = task(2L, "Task B", TaskStatus.COMPLETED, Priority.HIGH);
        when(taskRepository.findAll()).thenReturn(List.of(firstTask, secondTask));

        List<TaskResponse> responses = taskService.findAll(null, null);

        verify(taskRepository).findAll();
        verifyNoMoreInteractions(taskRepository);
        assertEquals(2, responses.size());
        assertEquals("Task A", responses.get(0).title());
        assertEquals("Task B", responses.get(1).title());
    }

    @Test
    void findAll_withStatusUsesStatusQuery() {
        Task task = task(1L, "Task A", TaskStatus.PENDING, Priority.LOW);
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of(task));

        List<TaskResponse> responses = taskService.findAll(TaskStatus.PENDING, null);

        verify(taskRepository).findByStatus(TaskStatus.PENDING);
        verifyNoMoreInteractions(taskRepository);
        assertEquals(1, responses.size());
        assertEquals(TaskStatus.PENDING, responses.get(0).status());
    }

    @Test
    void findAll_withPriorityUsesPriorityQuery() {
        Task task = task(1L, "Task A", TaskStatus.PENDING, Priority.HIGH);
        when(taskRepository.findByPriority(Priority.HIGH)).thenReturn(List.of(task));

        List<TaskResponse> responses = taskService.findAll(null, Priority.HIGH);

        verify(taskRepository).findByPriority(Priority.HIGH);
        verifyNoMoreInteractions(taskRepository);
        assertEquals(1, responses.size());
        assertEquals(Priority.HIGH, responses.get(0).priority());
    }

    @Test
    void findAll_withStatusAndPriorityUsesCombinedQuery() {
        Task task = task(1L, "Task A", TaskStatus.IN_PROGRESS, Priority.MEDIUM);
        when(taskRepository.findByStatusAndPriority(TaskStatus.IN_PROGRESS, Priority.MEDIUM)).thenReturn(List.of(task));

        List<TaskResponse> responses = taskService.findAll(TaskStatus.IN_PROGRESS, Priority.MEDIUM);

        verify(taskRepository).findByStatusAndPriority(TaskStatus.IN_PROGRESS, Priority.MEDIUM);
        verifyNoMoreInteractions(taskRepository);
        assertEquals(1, responses.size());
        assertEquals(TaskStatus.IN_PROGRESS, responses.get(0).status());
        assertEquals(Priority.MEDIUM, responses.get(0).priority());
    }

    @Test
    void findById_returnsMappedResponse() {
        Task task = task(7L, "Task A", TaskStatus.PENDING, Priority.LOW);
        when(taskRepository.findById(7L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.findById(7L);

        verify(taskRepository).findById(7L);
        verifyNoMoreInteractions(taskRepository);
        assertEquals(7L, response.id());
        assertEquals("Task A", response.title());
    }

    @Test
    void findById_throwsWhenTaskIsMissing() {
        when(taskRepository.findById(404L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(TaskNotFoundException.class, () -> taskService.findById(404L));

        assertEquals("Task not found with id 404", exception.getMessage());
        verify(taskRepository).findById(404L);
        verifyNoMoreInteractions(taskRepository);
    }

    @Test
    void update_trimsTitleAndSavesExistingTask() {
        Task existingTask = task(12L, "Old title", TaskStatus.PENDING, Priority.LOW);
        when(taskRepository.findById(12L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.onUpdate();
            return task;
        });
        TaskRequest request = new TaskRequest("  Updated title  ", "Updated description", Priority.HIGH, TaskStatus.IN_PROGRESS, DUE_DATE.plusDays(1));

        TaskResponse response = taskService.update(12L, request);

        verify(taskRepository).findById(12L);
        verify(taskRepository).save(taskCaptor.capture());
        verifyNoMoreInteractions(taskRepository);
        Task savedTask = taskCaptor.getValue();
        assertEquals("Updated title", savedTask.getTitle());
        assertEquals("Updated description", savedTask.getDescription());
        assertEquals(Priority.HIGH, savedTask.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, savedTask.getStatus());
        assertEquals(DUE_DATE.plusDays(1), savedTask.getDueDate());
        assertEquals(12L, response.id());
        assertEquals("Updated title", response.title());
    }

    @Test
    void delete_removesExistingTask() {
        Task existingTask = task(15L, "Delete me", TaskStatus.PENDING, Priority.MEDIUM);
        when(taskRepository.findById(15L)).thenReturn(Optional.of(existingTask));
        doNothing().when(taskRepository).delete(existingTask);

        taskService.delete(15L);

        verify(taskRepository).findById(15L);
        verify(taskRepository).delete(existingTask);
        verifyNoMoreInteractions(taskRepository);
    }

    @Test
    void markCompleted_updatesStatusAndSavesTask() {
        Task existingTask = task(21L, "Finish me", TaskStatus.IN_PROGRESS, Priority.HIGH);
        when(taskRepository.findById(21L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskResponse response = taskService.markCompleted(21L);

        verify(taskRepository).findById(21L);
        verify(taskRepository).save(taskCaptor.capture());
        verifyNoMoreInteractions(taskRepository);
        Task savedTask = taskCaptor.getValue();
        assertEquals(TaskStatus.COMPLETED, savedTask.getStatus());
        assertEquals(21L, response.id());
        assertEquals(TaskStatus.COMPLETED, response.status());
    }

    private static Task task(Long id, String title, TaskStatus status, Priority priority) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription("Description for " + title);
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(DUE_DATE);
        task.onCreate();
        return task;
    }
}

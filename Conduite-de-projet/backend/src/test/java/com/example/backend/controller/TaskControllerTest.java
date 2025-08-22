package com.example.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.OK;

import com.example.backend.model.Task;
import com.example.backend.model.TaskDTO;
import com.example.backend.service.TaskService;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private Task mockTask;
    private TaskDTO mockTaskDTO;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Initialize mock data
        mockTask = new Task();
        mockTask.setId(1L);
        mockTask.setTitle("Test Task");

        mockTaskDTO = new TaskDTO();
        mockTaskDTO.setTitle("New Task");
    }

    @Test
    void testCreateTaskFailure() {
        when(taskService.createTask(1L, mockTaskDTO)).thenThrow(new RuntimeException("Creation error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                taskController.createTask(1L, mockTaskDTO));

        assertEquals("Creation error", exception.getMessage());
    }

    @Test
    void testUpdateTaskSuccess() {
        TaskDTO updatedTaskDTO = new TaskDTO();
        updatedTaskDTO.setTitle("Updated Task");
        mockTask.setTitle("Updated Task");

        when(taskService.update(1L, updatedTaskDTO)).thenReturn(mockTask);

        ResponseEntity<Task> response = taskController.updateTask(1L, 1L, updatedTaskDTO);

        assertNotNull(response);
        assertEquals(OK, response.getStatusCode());
        assertEquals("Updated Task", Objects.requireNonNull(response.getBody()).getTitle());
    }

    @Test
    void testUpdateTaskNotFound() {
        TaskDTO updatedTaskDTO = new TaskDTO();
        updatedTaskDTO.setTitle("Updated Task");

        when(taskService.update(1L, updatedTaskDTO)).thenThrow(new RuntimeException("Task not found"));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                taskController.updateTask(1L, 1L, updatedTaskDTO));

        assertEquals("Task not found", exception.getMessage());
    }

    @Test
    void testDeleteTaskSuccess() {
        doNothing().when(taskService).deleteById(1L);

        ResponseEntity<?> response = taskController.deleteTask(1L, 1L);

        assertNotNull(response);
        assertEquals(OK, response.getStatusCode());
    }

    @Test
    void testDeleteTaskFailure() {
        doThrow(new RuntimeException("Delete error")).when(taskService).deleteById(1L);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                taskController.deleteTask(1L, 1L));

        assertEquals("Delete error", exception.getMessage());
    }
}

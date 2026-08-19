package com.example.taskmanagement.task;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "Title is mandatory")
        @Size(max = 160, message = "Title must be 160 characters or less")
        String title,

        String description,

        @NotNull(message = "Priority is mandatory")
        Priority priority,

        @NotNull(message = "Status is mandatory")
        TaskStatus status,

        @NotNull(message = "Due date is mandatory")
        @FutureOrPresent(message = "Due date cannot be a past date")
        LocalDate dueDate
) {
}

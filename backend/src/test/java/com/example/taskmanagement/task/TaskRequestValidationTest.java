package com.example.taskmanagement.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TaskRequestValidationTest {
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void validRequestHasNoViolations() {
        TaskRequest request = new TaskRequest(
                "Task title",
                "Task description",
                Priority.MEDIUM,
                TaskStatus.PENDING,
                LocalDate.now().plusDays(1)
        );

        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankTitleProducesTitleViolation() {
        TaskRequest request = new TaskRequest(
                " ",
                "Task description",
                Priority.MEDIUM,
                TaskStatus.PENDING,
                LocalDate.now().plusDays(1)
        );

        Set<String> messages = validator.validate(request).stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toSet());

        assertTrue(messages.contains("Title is mandatory"));
    }

    @Test
    void longTitleProducesLengthViolation() {
        TaskRequest request = new TaskRequest(
                "x".repeat(161),
                "Task description",
                Priority.MEDIUM,
                TaskStatus.PENDING,
                LocalDate.now().plusDays(1)
        );

        Set<String> messages = validator.validate(request).stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toSet());

        assertTrue(messages.contains("Title must be 160 characters or less"));
    }

    @Test
    void missingRequiredFieldsProduceExpectedViolations() {
        TaskRequest request = new TaskRequest(
                "Task title",
                "Task description",
                null,
                null,
                null
        );

        Set<String> messages = validator.validate(request).stream()
                .map(violation -> violation.getMessage())
                .collect(Collectors.toSet());

        assertEquals(3, messages.size());
        assertTrue(messages.contains("Priority is mandatory"));
        assertTrue(messages.contains("Status is mandatory"));
        assertTrue(messages.contains("Due date is mandatory"));
    }
}

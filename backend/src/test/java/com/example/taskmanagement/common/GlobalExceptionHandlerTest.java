package com.example.taskmanagement.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.taskmanagement.task.TaskNotFoundException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFound_returnsNotFoundErrorResponse() {
        ResponseEntityWithBody response = wrap(handler.handleNotFound(new TaskNotFoundException(42L)));

        assertEquals(404, response.status());
        assertEquals(404, response.body().status());
        assertEquals("Not Found", response.body().error());
        assertEquals("Task not found with id 42", response.body().message());
        assertNotNull(response.body().timestamp());
        assertTrue(response.body().fieldErrors().isEmpty());
    }

    @Test
    void handleValidation_collectsFieldErrors() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("taskRequest", "title", "Title is mandatory"),
                new FieldError("taskRequest", "dueDate", "Due date is mandatory")
        ));

        ResponseEntityWithBody response = wrap(handler.handleValidation(exception));

        assertEquals(400, response.status());
        assertEquals(400, response.body().status());
        assertEquals("Bad Request", response.body().error());
        assertEquals("Validation failed", response.body().message());
        assertEquals(Map.of(
                "title", "Title is mandatory",
                "dueDate", "Due date is mandatory"
        ), response.body().fieldErrors());
    }

    @Test
    void handleBadRequest_returnsGenericInvalidValueMessage() {
        ResponseEntityWithBody response = wrap(handler.handleBadRequest(new HttpMessageNotReadableException(
                "Invalid JSON",
                null,
                new HttpInputMessage() {
                    @Override
                    public InputStream getBody() {
                        return new ByteArrayInputStream(new byte[0]);
                    }

                    @Override
                    public HttpHeaders getHeaders() {
                        return new HttpHeaders();
                    }
                }
        )));

        assertEquals(400, response.status());
        assertEquals(400, response.body().status());
        assertEquals("Bad Request", response.body().error());
        assertEquals("Invalid request value. Check enum values and date format.", response.body().message());
        assertTrue(response.body().fieldErrors().isEmpty());
    }

    private static ResponseEntityWithBody wrap(org.springframework.http.ResponseEntity<ApiError> responseEntity) {
        return new ResponseEntityWithBody(responseEntity.getStatusCode().value(), responseEntity.getBody());
    }

    private record ResponseEntityWithBody(int status, ApiError body) {
    }
}

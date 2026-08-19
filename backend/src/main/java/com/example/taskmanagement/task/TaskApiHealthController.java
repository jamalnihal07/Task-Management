package com.example.taskmanagement.task;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskApiHealthController {

    @GetMapping("/api")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}

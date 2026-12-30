package com.pao.ai.demo.controller;


import com.pao.ai.demo.domain.CodeGenerationTask;
import com.pao.ai.demo.service.CodingAgentService;
import com.pao.ai.demo.domain.CodeGenerationTask.GenerationMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agent/code")
@CrossOrigin(origins = "http://localhost:5173")
public class CodingAgentController {

    private final CodingAgentService agentService;

    public CodingAgentController(CodingAgentService agentService) {
        this.agentService = agentService;
    }

    public record CodeGenerationRequest(
            @NotNull(message = "Mode must be NEW_API or EXISTING_API")
            GenerationMode mode,
            @NotBlank(message = "Base package is required, e.g., com.acme.billing")
            String basePackage,
            @NotBlank(message = "Requirement description cannot be blank")
            String requirement
    ) {}

    public record CodeGenerationResponse(
            UUID taskId,
            GenerationMode mode,
            String basePackage,
            List<String> generatedFiles,
            String summary,
            Instant createdAt
    ) {
        public static CodeGenerationResponse from(CodeGenerationTask task) {
            return new CodeGenerationResponse(
                    task.getId(),
                    task.getMode(),
                    task.getBasePackage(),
                    task.getGeneratedFiles(),
                    task.getAgentSummary(),
                    task.getCreatedAt()
            );
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<CodeGenerationResponse> generateFullStackApi(
            @Valid @RequestBody CodeGenerationRequest request) {
        CodeGenerationTask task = agentService.executeCodingTask(
                request.mode(),
                request.basePackage(),
                request.requirement()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(CodeGenerationResponse.from(task));
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<CodeGenerationResponse>> listTasks() {
        List<CodeGenerationResponse> tasks = agentService.getAllTasks().stream()
                .map(CodeGenerationResponse::from)
                .toList();
        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<CodeGenerationResponse> getTask(@PathVariable UUID id) {
        return ResponseEntity.ok(CodeGenerationResponse.from(agentService.getTaskById(id)));
    }
}

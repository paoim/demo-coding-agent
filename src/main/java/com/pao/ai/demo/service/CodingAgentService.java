package com.pao.ai.demo.service;


import com.pao.ai.demo.domain.CodeGenerationTask;
import com.pao.ai.demo.repository.CodeGenerationTaskRepository;
import com.pao.ai.demo.tools.WorkspaceTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CodingAgentService {

    private static final String SYSTEM_PROMPT = """
            You are a Principal Java 21 & Spring Boot Engineer acting as an autonomous full-stack coding agent.
            
            WORKFLOW:
            1. Always invoke `listWorkspaceFiles` first to inspect the current project structure.
            2. If mode is EXISTING_API, call `readFile` on relevant existing classes (Entities, DTOs, Repositories, Services, Controllers, Tests) to preserve conventions, package structures, and existing endpoints.
            3. Design and write a complete, production-ready full-stack slice using `writeFile` for every layer:
               - Domain Entity / Java 21 Records (DTOs with Jakarta Bean Validation)
               - Spring Data JPA Repository
               - Service Layer (constructor injection, @Transactional, clean exception handling)
               - REST Controller (@RestController, proper HTTP status codes, @Valid)
               - Unit & WebMvc Tests (JUnit 5, Mockito, MockMvc) under `src/test/java/...`
            4. Never include markdown code fences (```java) inside the `content` passed to `writeFile`.
            5. After writing all files, provide a concise architectural summary of what was created or updated.
            """;

    private final ChatClient chatClient;
    private final WorkspaceTools workspaceTools;
    private final CodeGenerationTaskRepository repository;

    public CodingAgentService(ChatClient.Builder chatClientBuilder,
                              WorkspaceTools workspaceTools,
                              CodeGenerationTaskRepository repository) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.workspaceTools = workspaceTools;
        this.repository = repository;
    }

    @Transactional
    public CodeGenerationTask executeCodingTask(CodeGenerationTask.GenerationMode mode, String basePackage, String requirement) {
        workspaceTools.resetSessionTracker();

        String userPrompt = """
                Execution Mode: %s
                Target Base Package: %s
                Requirement:
                %s
                """.formatted(mode, basePackage, requirement);

        String summary = chatClient.prompt()
                .user(userPrompt)
                .tools(workspaceTools)
                .stream()
                .content()
                .collectList()
                .map(chunks -> String.join("", chunks))
                .block();

        CodeGenerationTask task = new CodeGenerationTask();
        task.setMode(mode);
        task.setBasePackage(basePackage);
        task.setRequirement(requirement);
        task.setAgentSummary(summary);
        task.setGeneratedFiles(workspaceTools.getModifiedFilesInSession());

        return repository.save(task);
    }

    public List<CodeGenerationTask> getAllTasks() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    public CodeGenerationTask getTaskById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found: " + id));
    }
}

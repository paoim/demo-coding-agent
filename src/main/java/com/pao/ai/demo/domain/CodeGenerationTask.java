package com.pao.ai.demo.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "code_generation_tasks")
public class CodeGenerationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenerationMode mode;

    @Column(nullable = false)
    private String basePackage;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String requirement;

    @Column(columnDefinition = "TEXT")
    private String agentSummary;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "task_generated_files", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "file_path")
    private List<String> generatedFiles = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public enum GenerationMode {
        NEW_API,
        EXISTING_API
    }

    public UUID getId() { return id; }
    public GenerationMode getMode() { return mode; }
    public void setMode(GenerationMode mode) { this.mode = mode; }
    public String getBasePackage() { return basePackage; }
    public void setBasePackage(String basePackage) { this.basePackage = basePackage; }
    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }
    public String getAgentSummary() { return agentSummary; }
    public void setAgentSummary(String agentSummary) { this.agentSummary = agentSummary; }
    public List<String> getGeneratedFiles() { return generatedFiles; }
    public void setGeneratedFiles(List<String> generatedFiles) { this.generatedFiles = generatedFiles; }
    public Instant getCreatedAt() { return createdAt; }
}

package com.pao.ai.demo.controller;

import com.pao.ai.demo.domain.CodeGenerationTask;
import com.pao.ai.demo.domain.CodeGenerationTask.GenerationMode;
import com.pao.ai.demo.service.CodingAgentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CodingAgentController.class)
class CodingAgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CodingAgentService agentService;

    @Test
    void shouldTriggerFullStackGenerationAndReturn201() throws Exception {
        CodeGenerationTask mockTask = new CodeGenerationTask();
        mockTask.setMode(GenerationMode.NEW_API);
        mockTask.setBasePackage("com.acme.inventory");
        mockTask.setRequirement("Create Product CRUD API");
        mockTask.setAgentSummary("Generated Entity, Repository, Service, Controller, and Tests.");
        mockTask.setGeneratedFiles(List.of(
                "src/main/java/com/acme/inventory/controller/ProductController.java"
        ));

        when(agentService.executeCodingTask(
                eq(GenerationMode.NEW_API),
                eq("com.acme.inventory"),
                any()
        )).thenReturn(mockTask);

        String payload = """
                {
                  "mode": "NEW_API",
                  "basePackage": "com.acme.inventory",
                  "requirement": "Create Product CRUD API with SKU, price, and stock quantity."
                }
                """;

        mockMvc.perform(post("/api/v1/agent/code/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mode").value("NEW_API"))
                .andExpect(jsonPath("$.generatedFiles").value(
                        "src/main/java/com/acme/inventory/controller/ProductController.java"
                ));
    }
}

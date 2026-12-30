package com.pao.ai.demo.repository;


import com.pao.ai.demo.domain.CodeGenerationTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CodeGenerationTaskRepository extends JpaRepository<CodeGenerationTask, UUID> {
    List<CodeGenerationTask> findAllByOrderByCreatedAtDesc();
}

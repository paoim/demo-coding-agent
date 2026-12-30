package com.pao.ai.demo.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorkspaceToolsTest {

    @TempDir
    Path tempDir;

    private WorkspaceTools workspaceTools;

    @BeforeEach
    void setUp() {
        workspaceTools = new WorkspaceTools(
                tempDir.toString(),
                List.of("src/main/java", "src/test/java")
        );
    }

    @Test
    void shouldAllowFilesInsideConfiguredSubdirectories() {
        String validPath = "src/main/java/com/acme/OrderService.java";
        String result = workspaceTools.writeFile(validPath, "package com.acme; public class OrderService {}");

        assertThat(result).contains("Successfully wrote");
        assertThat(workspaceTools.readFile(validPath)).contains("OrderService");
    }

    @Test
    void shouldBlockDirectoryTraversalAndAbsolutePaths() {
        assertThat(workspaceTools.writeFile("../escape.java", "bad")).contains("Access denied");
        assertThat(workspaceTools.readFile("/etc/passwd")).contains("Access denied");
    }

    @Test
    void shouldBlockUnapprovedDirectoriesInsideRoot() {
        // Even inside rootDir, writing outside allowed-subdirs is blocked
        String unauthorizedFolder = "src/main/resources/application.properties";
        assertThat(workspaceTools.writeFile(unauthorizedFolder, "server.port=9999")).contains("Access denied");
    }
}

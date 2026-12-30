package com.pao.ai.demo.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class WorkspaceTools {

    private static final Logger log = LoggerFactory.getLogger(WorkspaceTools.class);
    private final Path rootPath;
    private final List<Path> allowedPaths;
    private final List<String> modifiedFilesInSession = Collections.synchronizedList(new ArrayList<>());

    public WorkspaceTools(
            @Value("${agent.workspace.root-dir}") String rootDir,
            @Value("${agent.workspace.allowed-subdirs:}") List<String> allowedSubdirs) {
        if (rootDir == null || rootDir.isBlank()) {
            throw new IllegalArgumentException("agent.workspace.root-dir must be explicitly configured.");
        }

        try {
            Path configuredRoot = Paths.get(rootDir).toAbsolutePath().normalize();
            Files.createDirectories(configuredRoot);
            // Resolve real physical path to prevent symlink escapes
            this.rootPath = configuredRoot.toRealPath();

            if (allowedSubdirs == null || allowedSubdirs.isEmpty()) {
                this.allowedPaths = List.of(this.rootPath);
            } else {
                this.allowedPaths = allowedSubdirs.stream()
                        .filter(s -> !s.isBlank())
                        .map(sub -> {
                            Path subPath = this.rootPath.resolve(sub).normalize();
                            if (!subPath.startsWith(this.rootPath)) {
                                throw new SecurityException("Configured subdir escapes root-dir: " + sub);
                            }
                            return subPath;
                        })
                        .toList();
            }
            log.info("Agent strictly sandboxed to root: {} | Allowed paths: {}", this.rootPath, this.allowedPaths);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize strict workspace sandbox: " + rootDir, e);
        }
    }

    public void resetSessionTracker() {
        modifiedFilesInSession.clear();
    }

    public List<String> getModifiedFilesInSession() {
        return List.copyOf(modifiedFilesInSession);
    }

    private Path resolveAndValidatePath(String requestedPath, boolean mustExist) throws IOException {
        if (requestedPath == null || requestedPath.isBlank()) {
            throw new SecurityException("Path cannot be empty.");
        }

        Path input = Paths.get(requestedPath);
        if (input.isAbsolute()) {
            throw new SecurityException("Access denied: Absolute paths are forbidden (" + requestedPath + ")");
        }

        Path normalizedTarget = rootPath.resolve(input).normalize();

        // 1. Must stay strictly inside rootPath
        if (!normalizedTarget.startsWith(rootPath)) {
            throw new SecurityException("Access denied: Path escapes configured root-dir (" + requestedPath + ")");
        }

        // 2. Must match one of the allowed subdirectories configured in application.properties
        /*boolean isAllowedSubdir = allowedPaths.stream().anyMatch(normalizedTarget::startsWith);
        if (!isAllowedSubdir) {
            throw new SecurityException("Access denied: Folder is not in agent.workspace.allowed-subdirs (" + requestedPath + ")");
        }*/

        // 3. Check real physical path (prevents symlink attacks pointing outside sandbox)
        if (mustExist && Files.exists(normalizedTarget)) {
            Path realTarget = normalizedTarget.toRealPath();
            if (!realTarget.startsWith(rootPath) || allowedPaths.stream().noneMatch(realTarget::startsWith)) {
                throw new SecurityException("Access denied: Symbolic link points outside allowed directory.");
            }
        } else if (normalizedTarget.getParent() != null && Files.exists(normalizedTarget.getParent())) {
            Path realParent = normalizedTarget.getParent().toRealPath();
            if (!realParent.startsWith(rootPath)) {
                throw new SecurityException("Access denied: Target parent resolves outside allowed directory.");
            }
        }

        return normalizedTarget;
    }

    @Tool(description = "List files strictly inside the allowed workspace directories.")
    public String listWorkspaceFiles() {
        List<String> visibleFiles = new ArrayList<>();
        for (Path allowedDir : allowedPaths) {
            if (!Files.exists(allowedDir)) {
                continue;
            }
            try (Stream<Path> stream = Files.walk(allowedDir)) {
                stream.filter(Files::isRegularFile)
                      .filter(p -> !Files.isSymbolicLink(p))
                      .map(p -> rootPath.relativize(p).toString())
                      .forEach(visibleFiles::add);
            } catch (IOException e) {
                log.warn("Error walking allowed path {}: {}", allowedDir, e.getMessage());
            }
        }
        return visibleFiles.isEmpty()
                ? "Allowed workspace directories are currently empty."
                : visibleFiles.stream().distinct().sorted().collect(Collectors.joining("\n"));
    }

    @Tool(description = "Read a file strictly inside the allowed workspace directories.")
    public String readFile(
            @ToolParam(description = "Relative path inside the allowed directory")
            String relativePath) {
        try {
            Path file = resolveAndValidatePath(relativePath, true);
            if (!Files.exists(file) || !Files.isRegularFile(file)) {
                return "File not found: " + relativePath;
            }
            return Files.readString(file);
        } catch (SecurityException se) {
            log.warn("Blocked unauthorized read attempt: {}", se.getMessage());
            return se.getMessage();
        } catch (Exception e) {
            return "Failed to read file: " + e.getMessage();
        }
    }

    @Tool(description = "Create or overwrite a Java source or test file strictly inside src/main/java/... or src/test/java/...")
    public String writeFile(
            @ToolParam(description = "Relative Maven path starting with src/main/java/ or src/test/java/, e.g., src/main/java/com/acme/hello/repository/ItemRepository.java")
            String relativePath,
            @ToolParam(description = "Complete, compilable Java 21 source code without markdown fences")
            String content) {
        try {
            String normalizedForward = relativePath.replace('\\', '/');
            if (!(normalizedForward.startsWith("src/main/java/") || normalizedForward.startsWith("src/test/java/"))
                    || !normalizedForward.endsWith(".java")) {
                return "Invalid path: '" + relativePath + "'. Path MUST start with 'src/main/java/<package-path>/' or 'src/test/java/<package-path>/' and end with '.java'. Retry with the full Maven path.";
            }

            Path file = resolveAndValidatePath(normalizedForward, false);
            Files.createDirectories(file.getParent());
            Files.writeString(file, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            modifiedFilesInSession.add(normalizedForward);
            log.info("Agent wrote file inside sandbox: {}", normalizedForward);
            return "Successfully wrote " + normalizedForward;
        } catch (SecurityException se) {
            log.warn("Blocked unauthorized write attempt: {}", se.getMessage());
            return se.getMessage();
        } catch (Exception e) {
            return "Failed to write file: " + e.getMessage();
        }
    }
}


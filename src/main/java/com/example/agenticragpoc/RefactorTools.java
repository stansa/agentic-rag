package com.example.agenticragpoc;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RefactorTools {

    private static final String TEMP_REPO_DIR = "/tmp/cloned-repo"; // Temporary directory for cloning

    @Tool(name = "GitFetcher", description = "Clone GitHub repo and fetch specific file content")
    public String fetchFile(String repoUrl, String filePath) {
        try {
            repoUrl = repoUrl.trim().replaceAll("[./]+$", "");
            Path repoDirPath;
            if (repoUrl.startsWith("http") || repoUrl.startsWith("git@")) {
                // Remote URL: Clone
                File repoDir = new File(TEMP_REPO_DIR);
                if (repoDir.exists()) {
                    deleteDirectory(repoDir);
                }
                Git git = Git.cloneRepository()
                        .setURI(repoUrl)
                        .setDirectory(repoDir)
                        .call();
                repoDirPath = repoDir.toPath();
            } else {
                // Local path: Use directly
                repoDirPath = Path.of(repoUrl);
            }

            Path fullPath = repoDirPath.resolve(filePath);

            System.out.println("RepDirPath: " + repoDirPath.toString());
            System.out.println("Fullpath: " + fullPath);

            if (Files.exists(fullPath)) {
                return Files.readString(fullPath);
            } else {
                System.out.println("FilePath: " +  Path.of(filePath).getFileName().toString());
                // Recursive search if not found at exact path
                Optional<Path> foundPath = findFile(repoDirPath, Path.of(filePath).getFileName().toString());
                if (foundPath.isPresent()) {
                    return Files.readString(foundPath.get());
                } else {
                    return "File not found: " + filePath;
                }
            }
        } catch (GitAPIException | IOException e) {
            return "Error fetching file: " + e.getMessage();
        }
    }

    // Helper to recursively find file by name
    private Optional<Path> findFile(Path root, String fileName) throws IOException {
        final List<Path> found = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                if (file.getFileName().toString().equals(fileName)) {
                    found.add(file);
                    return FileVisitResult.TERMINATE; // Stop after first match
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return found.stream().findFirst();
    }

    @Tool(name = "CodeParser", description = "Parse Java code into AST and extract method names")
    public String parseCode(String code) {
        JavaParser javaParser = new JavaParser();
        CompilationUnit cu = javaParser.parse(code).getResult().orElse(null);
        if (cu == null) {
            return "Invalid Java code";
        }

        // Extract method names as an example of AST extraction
        List<String> methodNames = new ArrayList<>();
        cu.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(MethodDeclaration n, Void arg) {
                super.visit(n, arg);
                methodNames.add(n.getNameAsString());
            }
        }, null);

        return "Extracted methods: " + String.join(", ", methodNames);
    }

    // Helper method to delete directory (for remote clones)
    private void deleteDirectory(File directory) throws IOException {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        Files.deleteIfExists(directory.toPath());
    }
}
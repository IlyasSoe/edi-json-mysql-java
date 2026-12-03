package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReadDirectoryInput {
    private final Path path;

    public ReadDirectoryInput(String path) {
        this.path = Path.of(path);
    }

    public List<Path> getPathJsons() throws IOException {
        try (var jsonPaths = Files.walk(this.path).filter(p -> p.toString().endsWith(".json"))) {
            return jsonPaths.toList();
        }
    }

    public static void main(String[] args) throws IOException {
        ReadDirectoryInput instance = new ReadDirectoryInput("src/main/resources/inputs");
        List<Path> files = instance.getPathJsons();
        files.forEach(System.out::println);
    }

}

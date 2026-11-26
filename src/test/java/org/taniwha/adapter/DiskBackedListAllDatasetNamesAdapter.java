package org.taniwha.adapter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.taniwha.port.ListAllDatasetNamesPort;

public class DiskBackedListAllDatasetNamesAdapter implements ListAllDatasetNamesPort {

    private final Path datasetsDir;

    public DiskBackedListAllDatasetNamesAdapter(Path basePath) {
        this.datasetsDir = basePath.resolve("datasets");
    }

    @Override
    public List<String> list() {
        if (!Files.isDirectory(datasetsDir)) {
            return List.of();
        }
        try (var s = Files.list(datasetsDir)) {
            return s.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

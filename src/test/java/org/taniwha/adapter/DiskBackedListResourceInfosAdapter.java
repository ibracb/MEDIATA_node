package org.taniwha.adapter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.taniwha.dto.FileInfoDto;
import org.taniwha.model.FileCategory;
import org.taniwha.port.ListResourceInfosPort;

public class DiskBackedListResourceInfosAdapter implements ListResourceInfosPort {

    private final Path basePath;

    public DiskBackedListResourceInfosAdapter(Path basePath) {
        this.basePath = basePath;
    }

    @Override
    public List<FileInfoDto> list(FileCategory category) {
        Path dir = dirFor(category);
        try {
            if (!Files.isDirectory(dir)) {
                return List.of();
            }
            List<FileInfoDto> out = new ArrayList<>();
            try (var stream = Files.list(dir)) {
                stream.filter(Files::isRegularFile).forEach(p -> {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(p, BasicFileAttributes.class);
                        long createdMs = attrs.creationTime().toMillis();
                        long modifiedMs = attrs.lastModifiedTime().toMillis();
                        out.add(new FileInfoDto(
                                p.getFileName().toString(),
                                attrs.size(),
                                createdMs,
                                modifiedMs
                        ));
                    } catch (IOException e) {
                        // skip unreadable file
                    }
                });
            }
            out.sort(Comparator.comparing(FileInfoDto::getName, String.CASE_INSENSITIVE_ORDER));
            return out;
        } catch (IOException e) {
            return List.of();
        }
    }

    private Path dirFor(FileCategory category) {
        return switch (category) {
            case DATASETS -> basePath.resolve("datasets");
            case MAPPED_DATASETS -> basePath.resolve("mapped_datasets");
            case FHIR_MAPPINGS -> basePath.resolve("fhir_mappings");
            case DATASET_ELEMENTS -> basePath.resolve("dataset_elements");
            case DATASET_METADATA -> basePath.resolve("dataset_metadata");
        };
    }

}

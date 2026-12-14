package org.taniwha.adapter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.List;

import org.taniwha.dto.FileInfoDto;
import org.taniwha.port.DatasetPort;

/**
 * Test double that serves datasets straight from a {@code datasets} folder, with no
 * filtering at all: it stands in for a real source in the tests of the services that
 * consume the dataset port.
 */
public class DiskBackedDatasetAdapter implements DatasetPort {

    private final Path datasetsDir;

    public DiskBackedDatasetAdapter(Path basePath) {
        this.datasetsDir = basePath.resolve("datasets");
    }

    @Override
    public List<String> listAllNames() {
        return listInfos().stream()
                .map(FileInfoDto::getName)
                .toList();
    }

    @Override
    public List<FileInfoDto> listInfos() {
        if (!Files.isDirectory(datasetsDir)) {
            return List.of();
        }
        try (var s = Files.list(datasetsDir)) {
            return s.filter(Files::isRegularFile)
                    .map(DiskBackedDatasetAdapter::toInfo)
                    .sorted(Comparator.comparing(FileInfoDto::getName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static FileInfoDto toInfo(Path path) {
        try {
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);

            long createdMs = attrs.creationTime() != null
                    ? attrs.creationTime().toMillis()
                    : attrs.lastModifiedTime().toMillis();

            long modifiedMs = attrs.lastModifiedTime() != null
                    ? attrs.lastModifiedTime().toMillis()
                    : createdMs;

            return new FileInfoDto(path.getFileName().toString(), attrs.size(), createdMs, modifiedMs);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

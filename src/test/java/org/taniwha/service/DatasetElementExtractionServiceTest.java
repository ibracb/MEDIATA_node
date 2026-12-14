package org.taniwha.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.taniwha.adapter.DiskBackedDatasetAdapter;
import org.taniwha.port.DatasetPort;
import org.taniwha.security.FileFilter;
import org.taniwha.selector.DirectorySelector;
import org.taniwha.util.FileLister;

class DatasetElementExtractionServiceTest {

    @TempDir
    Path baseDir;

    @Test
    void naturalLanguageColumnsExposeTypeMarkerInsteadOfExampleText() throws Exception {
        Path datasets = Files.createDirectories(baseDir.resolve("datasets"));
        String rows = IntStream.range(0, 11)
                .mapToObj(i -> "Patient " + i + " reports a distinct change in daily mobility;" + i)
                .reduce("note;score\n", (text, row) -> text + row + "\n");
        Files.writeString(datasets.resolve("notes.csv"), rows);

        DatasetPort datasetPort = new DiskBackedDatasetAdapter(baseDir);;
        FileFilter fileFilter = mock(FileFilter.class);
        doNothing().when(fileFilter).validate(any(Path.class));
        FileLister fileLister = new FileLister(fileFilter, new DirectorySelector(baseDir.toString()));
        FileService fileService = new FileService(datasetPort, fileFilter, fileLister, baseDir.toString());
        DatasetElementExtractionService service = new DatasetElementExtractionService(
                fileService, new DataProcessingService(fileFilter));

        var result = service.extractDatasetElements(List.of("notes.csv"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getElements())
                .anySatisfy(element -> {
                    assertThat(element.getColumn()).isEqualTo("note");
                    assertThat(element.getValues()).containsExactly("Natural Language");
                });
    }

    @Test
    void rareCategoryNamesCannotBypassDiscoveryThroughMetadataExtraction() throws Exception {
        Path datasets = Files.createDirectories(baseDir.resolve("datasets"));
        Files.writeString(datasets.resolve("rare.csv"), "diagnosis\n" + "common\n".repeat(12) + "protected-rare-label\n");
        DatasetPort datasetPort = new DiskBackedDatasetAdapter(baseDir);
        FileFilter filter = new FileFilter();
        FileLister fileLister = new FileLister(filter, new DirectorySelector(baseDir.toString()));
        var service = new DatasetElementExtractionService(new FileService(datasetPort, filter, fileLister,
        		baseDir.toString()), new DataProcessingService(filter));
        assertThat(service.extractDatasetElements(List.of("rare.csv")).get(0).getElements()).isEmpty();
    }

    @Test
    void columnsWithFiveOrFewerObservationsAreNotExtracted() throws Exception {
        Path datasets = Files.createDirectories(baseDir.resolve("datasets"));
        Files.writeString(datasets.resolve("small.csv"),
                "private_note;score\nOne;1\nTwo;2\nThree;3\nFour;4\nFive;5\n");

        DatasetPort datasetPort = new DiskBackedDatasetAdapter(baseDir);
        FileFilter fileFilter = mock(FileFilter.class);
        doNothing().when(fileFilter).validate(any(Path.class));
        FileLister fileLister = new FileLister(fileFilter, new DirectorySelector(baseDir.toString()));
        FileService fileService = new FileService(datasetPort, fileFilter, fileLister, baseDir.toString());
        DatasetElementExtractionService service = new DatasetElementExtractionService(
                fileService, new DataProcessingService(fileFilter));

        var result = service.extractDatasetElements(List.of("small.csv"));
        assertThat(result.get(0).getElements()).isEmpty();
    }
}

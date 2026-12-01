package org.taniwha.selector;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.taniwha.model.FileCategory;

class DirectorySelectorTest {

    @TempDir
    Path tempBase;

    @Test
    void selectDirectory_mapsEachCategoryToItsDirectory() {
        DirectorySelector selector = new DirectorySelector(tempBase.toString());

        assertThat(selector.selectDirectory(FileCategory.DATASETS))
                .isEqualTo(tempBase.resolve("datasets"));
        assertThat(selector.selectDirectory(FileCategory.FHIR_MAPPINGS))
                .isEqualTo(tempBase.resolve("fhir_mappings"));
        assertThat(selector.selectDirectory(FileCategory.DATASET_ELEMENTS))
                .isEqualTo(tempBase.resolve("dataset_elements"));
        assertThat(selector.selectDirectory(FileCategory.DATASET_METADATA))
                .isEqualTo(tempBase.resolve("dataset_metadata"));
    }

    @Test
    void selectDirectory_mappedDatasetsPointsToDatasetsFolder() {
        DirectorySelector selector = new DirectorySelector(tempBase.toString());

        assertThat(selector.selectDirectory(FileCategory.MAPPED_DATASETS))
                .isEqualTo(selector.selectDirectory(FileCategory.DATASETS));
    }

    @Test
    void selectDirectory_normalizesBasePath() {
        DirectorySelector selector = new DirectorySelector(tempBase.resolve("a/../b").toString());

        Path selected = selector.selectDirectory(FileCategory.DATASETS);

        assertThat(selected).isEqualTo(tempBase.resolve("b").resolve("datasets"));
        assertThat(selected.toString()).doesNotContain("..");
    }

    @Test
    void selectDirectory_worksWhenDirectoryDoesNotExist() {
        DirectorySelector selector = new DirectorySelector(tempBase.toString());

        assertThat(selector.selectDirectory(FileCategory.DATASET_METADATA))
                .isEqualTo(tempBase.resolve("dataset_metadata"))
                .doesNotExist();
    }

    @Test
    void selectDirectory_nullCategory_throwsIllegalArgumentException() {
        DirectorySelector selector = new DirectorySelector(tempBase.toString());

        assertThatThrownBy(() -> selector.selectDirectory(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("FileCategory cannot be null");
    }

}

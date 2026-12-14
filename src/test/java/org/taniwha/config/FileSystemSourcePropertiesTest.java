package org.taniwha.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.taniwha.config.FileSystemSourceProperties.FileSource;

/**
 * Tests the {@code app.sources.file-system[*]} binding performed by
 * {@link FileSystemSourceProperties#from(Environment)}.
 */
class FileSystemSourcePropertiesTest {

    @Test
    void from_withoutConfiguration_returnsEmptyList() {
        FileSystemSourceProperties properties = FileSystemSourceProperties.from(environment(Map.of()));

        assertThat(properties.getSources()).isEmpty();
    }

    @Test
    void from_bindsEachIndexedConnection() {
        FileSystemSourceProperties properties = FileSystemSourceProperties.from(environment(Map.of(
                "app.sources.file-system[0].path", "/data/primary",
                "app.sources.file-system[0].name", "primary",
                "app.sources.file-system[1].path", "/data/secondary")));

        List<FileSource> sources = properties.getSources();
        assertThat(sources).hasSize(2);
        assertThat(sources.get(0).path()).isEqualTo("/data/primary");
        assertThat(sources.get(0).name()).isEqualTo("primary");
        assertThat(sources.get(1).path()).isEqualTo("/data/secondary");
        assertThat(sources.get(1).name()).isNull();
    }

    @Test
    void from_blankValues_bindsBlankStrings() {
        FileSystemSourceProperties properties = FileSystemSourceProperties.from(environment(Map.of(
                "app.sources.file-system[0].path", "",
                "app.sources.file-system[0].name", "")));

        List<FileSource> sources = properties.getSources();
        assertThat(sources).hasSize(1);
        assertThat(sources.get(0).hasPath()).isFalse();
        assertThat(sources.get(0).hasName()).isFalse();
    }

    @Test
    void from_nullList_returnsEmptyList() {
        assertThat(new FileSystemSourceProperties(null).getSources()).isEmpty();
    }

    @Test
    void source_reportsPathAndNameAsPresentOnlyWhenUsable() {
        assertThat(new FileSource(" /data ", null).hasPath()).isTrue();
        assertThat(new FileSource(null, "").hasName()).isFalse();
    }

    private Environment environment(Map<String, Object> values) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", values));
        return environment;
    }
}

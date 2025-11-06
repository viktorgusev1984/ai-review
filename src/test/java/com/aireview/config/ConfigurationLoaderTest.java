package com.aireview.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConfigurationLoaderTest {
    private final ConfigurationLoader loader = new ConfigurationLoader();

    @ParameterizedTest
    @ValueSource(strings = {"sample.yaml", "sample.json", "sample.env"})
    void loadsConfigurationFromSupportedFormats(String filename) throws IOException {
        Path path = Path.of("src/test/resources/config").resolve(filename).toAbsolutePath();

        AiReviewConfig config = loader.load(path);

        assertThat(config).isNotNull();
        assertThat(config.values()).isNotEmpty();
    }

    @Test
    void throwsWhenConfigMissing() {
        IOException exception = assertThrows(IOException.class, () -> loader.load(Path.of("missing.yaml")));
        assertThat(exception.getMessage()).contains("Configuration file not found");
    }
}

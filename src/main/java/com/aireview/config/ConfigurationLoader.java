package com.aireview.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public final class ConfigurationLoader {
    private static final List<String> DEFAULT_CANDIDATES = List.of(
            ".ai-review.yaml",
            ".ai-review.yml",
            ".ai-review.json",
            ".ai-review.env"
    );

    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    public AiReviewConfig load(Path configPath) throws IOException {
        Path resolvedPath = resolve(configPath).orElseThrow(() ->
                new IOException("Configuration file not found. Supported names: " + DEFAULT_CANDIDATES));
        String filename = resolvedPath.getFileName().toString().toLowerCase(Locale.ROOT);
        Map<String, Object> values;
        if (filename.endsWith(".yaml") || filename.endsWith(".yml")) {
            values = yamlMapper.readValue(resolvedPath.toFile(), new TypeReference<>() {});
        } else if (filename.endsWith(".json")) {
            values = jsonMapper.readValue(resolvedPath.toFile(), new TypeReference<>() {});
        } else if (filename.endsWith(".env")) {
            values = parseEnvFile(resolvedPath);
        } else {
            throw new IOException("Unsupported configuration file format: " + filename);
        }
        return new AiReviewConfig(values);
    }

    private Optional<Path> resolve(Path configPath) {
        if (configPath != null) {
            Path normalized = configPath.toAbsolutePath().normalize();
            if (Files.isRegularFile(normalized)) {
                return Optional.of(normalized);
            }
        }
        Path currentDir = Path.of("").toAbsolutePath();
        return DEFAULT_CANDIDATES.stream()
                .map(currentDir::resolve)
                .filter(Files::isRegularFile)
                .findFirst();
    }

    private Map<String, Object> parseEnvFile(Path path) throws IOException {
        Map<String, Object> root = new LinkedHashMap<>();
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            lines.map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .forEach(line -> applyEnvLine(root, line));
        }
        return root;
    }

    @SuppressWarnings("unchecked")
    private void applyEnvLine(Map<String, Object> root, String line) {
        int separatorIndex = line.indexOf('=');
        if (separatorIndex <= 0) {
            return;
        }
        String key = line.substring(0, separatorIndex).trim();
        String value = line.substring(separatorIndex + 1).trim();
        String[] segments = key.split("\\.");
        Map<String, Object> current = root;
        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];
            if (i == segments.length - 1) {
                current.put(segment, stripQuotes(value));
            } else {
                Object nested = current.get(segment);
                Map<String, Object> next;
                if (nested instanceof Map<?, ?> existing) {
                    next = cast(existing);
                } else {
                    next = new LinkedHashMap<>();
                    current.put(segment, next);
                }
                current = next;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> cast(Map<?, ?> map) {
        return (Map<String, Object>) map;
    }

    private String stripQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '\"' && last == '\"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}

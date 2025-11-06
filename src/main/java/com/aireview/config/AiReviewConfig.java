package com.aireview.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class AiReviewConfig {
    private final Map<String, Object> values;

    public AiReviewConfig(Map<String, Object> values) {
        this.values = values == null ? Map.of() : Collections.unmodifiableMap(flatCopy(values));
    }

    public Map<String, Object> values() {
        return values;
    }

    public Optional<String> llmProvider() {
        return getString("llm", "provider");
    }

    public Optional<String> vcsProvider() {
        return getString("vcs", "provider");
    }

    public Optional<Map<String, Object>> pipeline() {
        return getMap("vcs", "pipeline");
    }

    public Optional<Map<String, Object>> httpClient(String rootKey) {
        return getMap(rootKey, "http_client");
    }

    public Optional<String> httpClientUrl(String rootKey) {
        return httpClient(rootKey).map(map -> Objects.toString(map.get("api_url"), null));
    }

    public Optional<Integer> httpClientTimeoutSeconds(String rootKey) {
        return httpClient(rootKey).map(map -> {
            Object timeout = map.get("timeout");
            if (timeout instanceof Number number) {
                return number.intValue();
            }
            if (timeout instanceof String text) {
                try {
                    return Integer.parseInt(text.trim());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    private Optional<Map<String, Object>> getMap(String... keys) {
        Object result = traverse(values, keys);
        if (result instanceof Map<?, ?> map) {
            Map<String, Object> typed = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getKey() instanceof String key) {
                    typed.put(key, entry.getValue());
                }
            }
            return Optional.of(Collections.unmodifiableMap(typed));
        }
        return Optional.empty();
    }

    private Optional<String> getString(String... keys) {
        Object result = traverse(values, keys);
        if (result == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(result.toString());
    }

    private static Object traverse(Map<String, Object> source, String... keys) {
        Map<String, Object> current = source;
        Object value = null;
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            value = current.get(key);
            if (i == keys.length - 1) {
                return value;
            }
            if (!(value instanceof Map<?, ?> next)) {
                return null;
            }
            current = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : next.entrySet()) {
                if (entry.getKey() instanceof String strKey) {
                    current.put(strKey, entry.getValue());
                }
            }
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> flatCopy(Map<String, Object> source) {
        Map<String, Object> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Map<?, ?> map) {
                Map<String, Object> nested = new LinkedHashMap<>();
                for (Map.Entry<?, ?> nestedEntry : map.entrySet()) {
                    if (nestedEntry.getKey() instanceof String key) {
                        nested.put(key, nestedEntry.getValue());
                    }
                }
                copy.put(entry.getKey(), Collections.unmodifiableMap(flatCopy(nested)));
            } else if (value instanceof List<?> list) {
                copy.put(entry.getKey(), List.copyOf(list));
            } else {
                copy.put(entry.getKey(), value);
            }
        }
        return Collections.unmodifiableMap(copy);
    }
}

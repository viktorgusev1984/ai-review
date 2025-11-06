package com.aireview.service;

import com.aireview.config.AiReviewConfig;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public final class AiReviewEngine {
    public void run(AiReviewConfig config, ReviewMode mode) {
        System.out.println("\n=== AI Review ===");
        System.out.printf("Mode: %s%n", mode.displayName());
        System.out.printf("Started at: %s%n", Instant.now());

        printConfigSummary(config);

        System.out.println();
        System.out.println("This is a lightweight reference implementation.");
        System.out.println("Integrate your preferred LLM/VCS clients in AiReviewEngine.run().");
    }

    private void printConfigSummary(AiReviewConfig config) {
        Optional<String> llmProvider = config.llmProvider();
        Optional<String> vcsProvider = config.vcsProvider();

        if (llmProvider.isPresent()) {
            System.out.printf("LLM Provider: %s%n", llmProvider.get());
            config.httpClient("llm").ifPresent(client -> printHttpClient("LLM", client));
        } else {
            System.out.println("LLM Provider: not configured");
        }

        if (vcsProvider.isPresent()) {
            System.out.printf("VCS Provider: %s%n", vcsProvider.get());
            config.pipeline().ifPresent(pipeline -> {
                System.out.println("Pipeline settings:");
                pipeline.forEach((key, value) -> System.out.printf("  %s = %s%n", key, value));
            });
            config.httpClient("vcs").ifPresent(client -> printHttpClient("VCS", client));
        } else {
            System.out.println("VCS Provider: not configured");
        }
    }

    private void printHttpClient(String name, Map<String, Object> client) {
        System.out.printf("%s HTTP client:%n", name);
        client.forEach((key, value) -> System.out.printf("  %s = %s%n", key, value));
    }
}

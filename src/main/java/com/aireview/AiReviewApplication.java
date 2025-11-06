package com.aireview;

import com.aireview.cli.AiReviewRootCommand;
import picocli.CommandLine;

public final class AiReviewApplication {
    private AiReviewApplication() {
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new AiReviewRootCommand()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}

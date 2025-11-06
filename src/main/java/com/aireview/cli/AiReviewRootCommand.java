package com.aireview.cli;

import com.aireview.config.AiReviewConfig;
import com.aireview.config.ConfigurationLoader;
import com.aireview.service.AiReviewEngine;
import com.aireview.service.ReviewMode;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(
        name = "ai-review",
        mixinStandardHelpOptions = true,
        description = "AI-powered code review CLI written in Java",
        version = "ai-review 1.0.0",
        subcommands = {
                AiReviewRootCommand.RunCommand.class,
                AiReviewRootCommand.RunInlineCommand.class,
                AiReviewRootCommand.RunContextCommand.class,
                AiReviewRootCommand.RunSummaryCommand.class,
                AiReviewRootCommand.RunInlineReplyCommand.class,
                AiReviewRootCommand.RunSummaryReplyCommand.class
        }
)
public class AiReviewRootCommand implements Runnable {
    @Spec
    CommandSpec spec;

    @Option(names = {"-c", "--config"}, description = "Path to configuration file")
    private Path configPath;

    private final ConfigurationLoader configurationLoader = new ConfigurationLoader();
    private final AiReviewEngine engine = new AiReviewEngine();
    private AiReviewConfig cachedConfig;

    @Override
    public void run() {
        spec.commandLine().usage(System.out);
    }

    ConfigurationLoader configurationLoader() {
        return configurationLoader;
    }

    AiReviewEngine engine() {
        return engine;
    }

    AiReviewConfig config() {
        if (cachedConfig == null) {
            try {
                cachedConfig = configurationLoader.load(configPath);
            } catch (Exception ex) {
                throw new CommandLine.ExecutionException(spec.commandLine(),
                        "Failed to load configuration: " + ex.getMessage(), ex);
            }
        }
        return cachedConfig;
    }

    Path configPath() {
        return configPath;
    }

    private abstract static class AbstractModeCommand implements Callable<Integer> {
        @ParentCommand
        AiReviewRootCommand parent;

        @Override
        public Integer call() {
            AiReviewConfig config = parent.config();
            parent.engine().run(config, mode());
            return CommandLine.ExitCode.OK;
        }

        protected abstract ReviewMode mode();
    }

    @Command(name = "run", description = "Run the full review (inline + summary + context)")
    public static class RunCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.FULL;
        }
    }

    @Command(name = "run-inline", description = "Run inline review mode")
    public static class RunInlineCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.INLINE;
        }
    }

    @Command(name = "run-context", description = "Run context review mode")
    public static class RunContextCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.CONTEXT;
        }
    }

    @Command(name = "run-summary", description = "Run summary review mode")
    public static class RunSummaryCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.SUMMARY;
        }
    }

    @Command(name = "run-inline-reply", description = "Generate reply for inline comments")
    public static class RunInlineReplyCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.INLINE_REPLY;
        }
    }

    @Command(name = "run-summary-reply", description = "Generate reply for summary discussions")
    public static class RunSummaryReplyCommand extends AbstractModeCommand {
        @Override
        protected ReviewMode mode() {
            return ReviewMode.SUMMARY_REPLY;
        }
    }
}

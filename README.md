# AI Review (Java Edition)

AI Review is now a Java 17+ command line tool that showcases how AI-assisted code reviews can be orchestrated from a JVM workflow.
It provides the same high-level commands as the original Python prototype, but is implemented with Maven, Picocli, and Jackson.

## Requirements

- Java 17 or newer
- Maven 3.9+

## Building

```bash
mvn clean package
```

This produces a runnable JAR in `target/ai-review-1.0.0-SNAPSHOT.jar`.

## Usage

Run the CLI directly with Maven:

```bash
mvn exec:java -Dexec.mainClass=com.aireview.AiReviewApplication -- ai-review run --config path/to/.ai-review.yaml
```

Or invoke the packaged JAR:

```bash
java -jar target/ai-review-1.0.0-SNAPSHOT.jar run --config path/to/.ai-review.yaml
```

### Commands

- `ai-review run` – executes the full review workflow (inline, context, summary)
- `ai-review run-inline` – inline review only
- `ai-review run-context` – context review only
- `ai-review run-summary` – summary review only
- `ai-review run-inline-reply` – generate inline replies
- `ai-review run-summary-reply` – generate summary replies

### Configuration

The CLI searches for configuration files in the current working directory using the following precedence:

1. `.ai-review.yaml`
2. `.ai-review.yml`
3. `.ai-review.json`
4. `.ai-review.env`

You can also pass a custom file through `--config`.

YAML and JSON files are deserialized with Jackson. `.env` files are parsed using dotted keys to represent nesting (for example, `llm.provider=OPENAI`).

The `AiReviewEngine` class currently outputs a textual summary of the configuration and is meant to be extended with integrations for your LLM and VCS providers.

## Testing

```bash
mvn test
```

The included tests cover loading configuration files from all supported formats.

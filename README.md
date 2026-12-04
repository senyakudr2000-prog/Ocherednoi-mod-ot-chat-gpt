# GLaDOS AI — Minecraft 1.21.1 (Fabric)

A client-side AI companion mod for Minecraft 1.21.1.

## Planned integration
- OpenAI Chat Completions for the assistant brain.
- Fish Audio `POST /v1/tts` for spoken replies.
- In-game settings screen for both API keys (stored locally in the Minecraft config directory).
- Simple Voice Chat integration for voice communication.
- Explicit, permission-checked Minecraft actions.

## Build
Requires Java 21.

```bash
./gradlew build
```

The distributable JAR is written to `build/libs/`.

## Security
Never commit API keys. The mod stores keys in a local config file that must not be shared. API usage may incur charges; set provider-side spending limits and use a free Fish Audio model where eligible.

## Current status
The repository is being populated. A build is not considered ready until CI compiles it and the resulting JAR is tested in Minecraft 1.21.1 with the required dependencies.

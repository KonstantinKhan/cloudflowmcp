# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Kotlin MCP (Model Context Protocol) server built with Ktor. It exposes tools via the MCP SDK that can be consumed by AI clients.

## Build & Run Commands

```bash
./gradlew build          # Build everything
./gradlew test           # Run tests
./gradlew run            # Run the server (listens on port 8080)
./gradlew buildFatJar    # Build executable JAR with all dependencies
```

## Architecture

**Ktor Application Structure** (`src/main/kotlin/`):
- `Application.kt` - Entry point; configures modules via `Application.module()`
- `CloudflowMcp.kt` - MCP server configuration and tool definitions
- `Serialization.kt` - JSON content negotiation setup
- `HTTP.kt` - CORS configuration
- `Routing.kt` - HTTP route definitions

**MCP Server** (`CloudflowMcp.kt`):
- Uses `io.modelcontextprotocol:kotlin-sdk` for MCP implementation
- Tools are registered via `server.addTool()` with name, description, and input schema
- Server is configured in `configureMcpServer()` extension function

**Configuration**:
- `src/main/resources/application.conf` - Ktor server config (port 8080, module loading)
- `gradle/libs.versions.toml` - Dependency version catalog

## Key Technologies

- Kotlin 2.3.0
- Ktor 3.3.3 (Netty engine)
- MCP Kotlin SDK 0.8.1
- kotlinx.serialization for JSON
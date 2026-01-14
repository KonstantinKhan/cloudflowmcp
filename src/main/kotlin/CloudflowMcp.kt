package com.khan366kos.cloudflow

import io.ktor.server.application.Application
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.server.mcp
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class Ticket(
    val ticket_id: String,
    val subject: String,
    val status: String,
    val created_at: String,
    val last_updated: String
)

@Serializable
data class User(
    val user_id: Int,
    val email: String,
    val name: String,
    val plan: String,
    val account_status: String,
    val registration_date: String,
    val last_login: String,
    val failed_login_attempts_last_hour: Int,
    val last_login_error: String?,
    val active_tokens: Int,
    val api_requests_this_month: Int,
    val monthly_limit: JsonPrimitive,
    val open_tickets: List<Ticket>
)

@Serializable
data class UserData(
    val users: List<User>
)

private val json = Json { ignoreUnknownKeys = true }

fun loadUsers(): List<User> {
    val inputStream = object {}.javaClass.getResourceAsStream("/user_data.json")
        ?: throw IllegalStateException("user_data.json not found")
    val jsonString = inputStream.bufferedReader().use { it.readText() }
    return json.decodeFromString<UserData>(jsonString).users
}

fun configureServer(): Server {
    val users = loadUsers()

    val server = Server(
        serverInfo = Implementation(
            name = "CloudFlowMcpServer",
            version = "0.0.1",
        ),
        options = ServerOptions(
            capabilities = ServerCapabilities(
                tools = ServerCapabilities.Tools(listChanged = true),
            )
        )
    )

    server.addTool(
        name = "get_info",
        description = """
            Get information about the system user by user id
            """
            .trimIndent(),
        inputSchema = ToolSchema(
            properties = buildJsonObject {
                put("user_id", buildJsonObject {
                    put("type", "string")
                    put("description", "User ID")
                })
            }
        )
    ) { request ->
        val userId = request.arguments?.get("user_id")?.jsonPrimitive?.content?.toIntOrNull()

        if (userId == null) {
            return@addTool CallToolResult(
                content = listOf(TextContent(text = "Error: user_id is required and must be a valid number"))
            )
        }

        val user = users.find { it.user_id == userId }

        if (user == null) {
            return@addTool CallToolResult(
                content = listOf(TextContent(text = "User with id $userId not found"))
            )
        }

        CallToolResult(
            content = listOf(TextContent(text = json.encodeToString(User.serializer(), user)))
        )
    }

    return server

}

fun Application.configureMcpServer() {
    mcp {
        return@mcp configureServer()
    }
}
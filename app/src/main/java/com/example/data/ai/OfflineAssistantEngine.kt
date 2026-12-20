package com.example.data.ai

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Genuine deterministic on-device assistant engine. Handles real local computation,
 * code heuristics, JSON formatting, hashing, Base64, memory/file recall, and task synthesis
 * with zero network dependency.
 */
class OfflineAssistantEngine {

    fun respond(request: AiRequest): AiResponse.Success {
        val started = System.currentTimeMillis()
        val prompt = request.prompt.trim()
        val lower = prompt.lowercase()

        val reply = when {
            lower in listOf("hi", "hello", "hey", "raphael", "status", "system status") -> buildString {
                append("Notice. Yes, Master. All local systems are operational.\n\n")
                append("• Engine: Offline Local Core (Kotlin/JVM)\n")
                append("• Memories Indexed: ${request.memoryContext.size}\n")
                append("• Local Files Indexed: ${request.fileContext.size}\n")
                append("• Capabilities Ready: Math evaluation, JSON validation, Base64, SHA-256 hashing, code heuristics, memory search, and task planning.\n\n")
                append("For open-ended conversational reasoning, configure a custom OpenAI-compatible API endpoint in Settings.")
            }

            lower.startsWith("calc ") || lower.startsWith("calculate ") || lower.startsWith("eval ") -> {
                val expr = prompt.substringAfter(' ').trim()
                SafeMathEvaluator.evaluate(expr).fold(
                    onSuccess = { "Analysis complete.\n\nExpression: `$expr`\nResult: **${SafeMathEvaluator.formatResult(it)}**" },
                    onFailure = { "Error. Unable to evaluate `$expr`: ${it.message}." },
                )
            }

            looksLikeMath(prompt) -> {
                SafeMathEvaluator.evaluate(prompt).fold(
                    onSuccess = { "Analysis complete.\n\nExpression: `$prompt`\nResult: **${SafeMathEvaluator.formatResult(it)}**" },
                    onFailure = { "Error. Unable to parse expression: ${it.message}." },
                )
            }

            lower.startsWith("hash ") || lower.startsWith("sha256 ") -> {
                val text = prompt.substringAfter(' ').trim()
                "Digest computation complete.\n\nSHA-256:\n`${shaHex(text, "SHA-256")}`\n\nSHA-1:\n`${shaHex(text, "SHA-1")}`"
            }

            lower.startsWith("base64 encode ") -> {
                val input = prompt.substring(14)
                "Encoded:\n`${Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)}`"
            }

            lower.startsWith("base64 decode ") -> {
                val input = prompt.substring(14).trim()
                runCatching {
                    String(Base64.decode(input, Base64.DEFAULT), Charsets.UTF_8)
                }.fold(
                    onSuccess = { "Decoded:\n`$it`" },
                    onFailure = { "Invalid Base64 sequence: ${it.message}" },
                )
            }

            lower.startsWith("json ") || (prompt.startsWith("{") && prompt.endsWith("}")) || (prompt.startsWith("[") && prompt.endsWith("]")) -> {
                val raw = if (lower.startsWith("json ")) prompt.substring(5).trim() else prompt
                prettyPrintJson(raw).fold(
                    onSuccess = { "JSON validation passed.\n\n```json\n$it\n```" },
                    onFailure = { "JSON syntax error detected: ${it.message}" },
                )
            }

            lower.contains("memory") || lower.contains("remember") || lower.contains("recall") -> {
                val terms = extractKeywords(prompt).filterNot { it in listOf("memory", "remember", "recall", "what", "about", "show", "search") }
                val matches = if (terms.isEmpty()) request.memoryContext.take(6) else request.memoryContext.filter { mem ->
                    terms.any { term -> mem.contains(term, ignoreCase = true) }
                }
                if (matches.isEmpty()) {
                    "Memory Vault query returned 0 matching records. Save entries in the Memory module to enable persistent recall."
                } else {
                    buildString {
                        append("Notice. Retrieved ${matches.size} record(s) from Memory Vault:\n\n")
                        matches.forEachIndexed { idx, entry ->
                            append("${idx + 1}. $entry\n")
                        }
                    }.trim()
                }
            }

            lower.contains("file") || lower.contains("document") -> {
                val terms = extractKeywords(prompt).filterNot { it in listOf("file", "files", "document", "search", "find", "list", "show") }
                val matches = if (terms.isEmpty()) request.fileContext.take(6) else request.fileContext.filter { f ->
                    terms.any { term -> f.contains(term, ignoreCase = true) }
                }
                if (matches.isEmpty()) {
                    "No indexed files match that query. Import documents through the Files module (Android Storage Access Framework)."
                } else {
                    buildString {
                        append("Indexed file matches (${matches.size}):\n\n")
                        matches.forEach { append("• $it\n") }
                    }.trim()
                }
            }

            lower.contains("plan ") || lower.contains("task ") || lower.contains("roadmap") -> {
                val goal = prompt
                    .replace(Regex("^(plan|create task|task|roadmap)\\s+", RegexOption.IGNORE_CASE), "")
                    .trim()
                    .ifEmpty { "Target objective" }
                val steps = synthesizeLocalPlan(goal)
                buildString {
                    append("Structured execution plan generated locally for: **$goal**\n\n")
                    steps.forEachIndexed { i, step -> append("${i + 1}. $step\n") }
                    append("\nTip: Use the Skills → Task Planner tab to persist and track each step.")
                }
            }

            lower.contains("analyze code") || prompt.contains("{") && prompt.contains("}") && (prompt.contains("fun ") || prompt.contains("fn ") || prompt.contains("def ") || prompt.contains("class ")) -> {
                analyzeCodeSnippet(prompt)
            }

            lower == "help" || lower == "commands" -> buildString {
                append("Raphael Offline Command Index:\n\n")
                append("• `calc 2^10 + sqrt(144)` — Evaluate math expressions safely\n")
                append("• `hash <text>` — Compute SHA-256 and SHA-1 digests\n")
                append("• `base64 encode <text>` / `base64 decode <b64>`\n")
                append("• `json <raw>` — Validate and pretty-print JSON\n")
                append("• `recall <keyword>` — Query saved Memory Vault records\n")
                append("• `files <keyword>` — Search imported document excerpts\n")
                append("• `plan <objective>` — Synthesize a structured local task plan\n")
                append("• Paste Kotlin/Rust/Python code — Run static brace & hygiene analysis")
            }

            else -> {
                val memHits = searchOverlap(prompt, request.memoryContext)
                val fileHits = searchOverlap(prompt, request.fileContext)
                buildString {
                    append("Notice. Raphael is operating in **Offline Local Engine** mode.\n\n")
                    if (memHits.isNotEmpty() || fileHits.isNotEmpty()) {
                        append("Relevant local context located:\n")
                        memHits.take(3).forEach { append("• [Memory] $it\n") }
                        fileHits.take(2).forEach { append("• [File] $it\n") }
                        append("\n")
                    }
                    append("Local deterministic mode handles calculations (`calc ...`), JSON formatting, Base64, SHA-256 hashing, static code checks, memory recall, and task plans. ")
                    append("For full generative intelligence, connect an OpenAI-compatible API endpoint in **Settings** (type `help` for offline commands).")
                }
            }
        }

        return AiResponse.Success(
            text = reply,
            sourceLabel = "OFFLINE LOCAL CORE",
            isPlaceholder = false,
            latencyMs = (System.currentTimeMillis() - started).coerceAtLeast(1L),
        )
    }

    fun prettyPrintJson(raw: String): Result<String> = runCatching {
        val trimmed = raw.trim()
        when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString(2)
            trimmed.startsWith("[") -> JSONArray(trimmed).toString(2)
            else -> error("Input must start with '{' or '['")
        }
    }

    fun shaHex(input: String, algorithm: String): String {
        val bytes = MessageDigest.getInstance(algorithm).digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun analyzeCodeSnippet(code: String): String {
        val lines = code.lines()
        val nonBlank = lines.count { it.isNotBlank() }
        val openBraces = code.count { it == '{' }
        val closeBraces = code.count { it == '}' }
        val openParens = code.count { it == '(' }
        val closeParens = code.count { it == ')' }
        val todos = lines.withIndex().filter { it.value.contains("TODO", true) || it.value.contains("FIXME", true) }
        val hardHints = buildList {
            if (code.contains("!!")) add("Non-null assertion `!!` detected — prefer safe calls (`?.`) or `requireNotNull`.")
            if (code.contains("unwrap()", true)) add("Rust `.unwrap()` detected — consider `?` propagation or explicit `match`.")
            if (Regex("api[_-]?key\\s*=\\s*[\"']", RegexOption.IGNORE_CASE).containsMatchIn(code)) {
                add("Potential hardcoded credential pattern detected.")
            }
            if (code.contains("GlobalScope")) add("Coroutine `GlobalScope` detected — bind work to lifecycle scopes.")
            if (code.contains("Thread.sleep")) add("Blocking `Thread.sleep` detected — prefer coroutine `delay()`.")
        }

        return buildString {
            append("Static Code Inspection Complete:\n\n")
            append("• Total lines: ${lines.size} ($nonBlank non-blank)\n")
            append("• Brace balance: `{`=$openBraces / `}`=$closeBraces ${if (openBraces == closeBraces) "✓ OK" else "⚠ MISMATCH"}\n")
            append("• Paren balance: `(`=$openParens / `)`=$closeParens ${if (openParens == closeParens) "✓ OK" else "⚠ MISMATCH"}\n")
            append("• TODO/FIXME markers: ${todos.size}\n")
            if (hardHints.isNotEmpty()) {
                append("\nDiagnostics:\n")
                hardHints.forEach { append("• ⚠ $it\n") }
            } else {
                append("\nNo critical hygiene hazards detected by offline heuristics.")
            }
        }
    }

    fun synthesizeLocalPlan(goal: String): List<String> = listOf(
        "Clarify constraints, success criteria, and scope for \"$goal\".",
        "Inspect existing assets, references, and dependencies.",
        "Decompose core milestones into smallest verifiable modules.",
        "Implement the primary workflow and validate edge cases.",
        "Review performance, security, and error recovery paths.",
        "Finalize verification, record lessons in Memory Vault, and archive results.",
    )

    private fun looksLikeMath(text: String): Boolean {
        if (text.length > 64) return false
        val mathChars = text.all { it.isDigit() || it in " +-*/^().×÷−%" }
        val hasOperator = text.any { it in "+-*/^×÷−%" }
        return mathChars && hasOperator && text.any { it.isDigit() }
    }

    private fun extractKeywords(text: String): List<String> =
        text.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 }
            .distinct()

    private fun searchOverlap(query: String, items: List<String>): List<String> {
        val keywords = extractKeywords(query)
        if (keywords.isEmpty()) return emptyList()
        return items.filter { entry -> keywords.any { kw -> entry.contains(kw, ignoreCase = true) } }
    }
}

package com.example.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class WebFetchResult(
    val url: String,
    val title: String,
    val textExcerpt: String,
    val byteCount: Int,
)

/**
 * Fetches readable plain text from user-supplied HTTPS/HTTP pages for the Web Research module.
 */
object WebResearchFetcher {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchPageText(rawUrl: String): Result<WebFetchResult> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = rawUrl.trim()
            val normalized = when {
                trimmed.startsWith("https://") || trimmed.startsWith("http://") -> trimmed
                else -> "https://$trimmed"
            }
            val request = Request.Builder()
                .url(normalized)
                .header("User-Agent", "RaphaelAI-Android/1.0")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("HTTP ${resp.code}: ${resp.message}")
                }
                val html = resp.body?.string().orEmpty().take(220_000)
                val title = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                    .find(html)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    .orEmpty()
                    .ifBlank { normalized }

                val stripped = html
                    .replace(Regex("<script[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
                    .replace(Regex("<style[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
                    .replace(Regex("<[^>]+>"), " ")
                    .replace("&nbsp;", " ")
                    .replace("&amp;", "&")
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace("&quot;", "\"")
                    .replace("&#39;", "'")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(4000)

                WebFetchResult(
                    url = normalized,
                    title = title,
                    textExcerpt = stripped.ifBlank { "(No readable body text extracted.)" },
                    byteCount = html.length,
                )
            }
        }
    }
}

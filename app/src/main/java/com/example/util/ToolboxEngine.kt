package com.example.util

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ToolboxEngine {

    fun formatJson(input: String, indentSpaces: Int = 2): Result<String> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Enter JSON to format."))
        return try {
            val formatted = when {
                trimmed.startsWith("{") -> JSONObject(trimmed).toString(indentSpaces)
                trimmed.startsWith("[") -> JSONArray(trimmed).toString(indentSpaces)
                else -> return Result.failure(IllegalArgumentException("JSON must start with '{' or '['."))
            }
            Result.success(formatted)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(e.message ?: "Invalid JSON syntax."))
        }
    }

    fun minifyJson(input: String): Result<String> {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Enter JSON to minify."))
        return try {
            val minified = when {
                trimmed.startsWith("{") -> JSONObject(trimmed).toString()
                trimmed.startsWith("[") -> JSONArray(trimmed).toString()
                else -> return Result.failure(IllegalArgumentException("JSON must start with '{' or '['."))
            }
            Result.success(minified)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(e.message ?: "Invalid JSON syntax."))
        }
    }

    data class TextMetrics(
        val characters: Int,
        val charactersNoSpaces: Int,
        val words: Int,
        val uniqueWords: Int,
        val lines: Int,
        val paragraphs: Int,
        val bytesUtf8: Int,
        val readingMinutes: Int
    )

    fun analyzeText(input: String): TextMetrics {
        val wordsList = input.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        val uniqueWords = wordsList
            .map { it.lowercase(Locale.US).replace(Regex("[^a-z0-9']"), "") }
            .filter { it.isNotBlank() }
            .toSet()
            .size
        val lines = if (input.isEmpty()) 0 else input.lines().size
        val paragraphs = if (input.isBlank()) {
            0
        } else {
            input.trim().split(Regex("\\n\\s*\\n")).count { it.isNotBlank() }
        }
        val bytes = input.toByteArray(StandardCharsets.UTF_8).size
        val readingMinutes = if (wordsList.isEmpty()) 0 else max(1, ceil(wordsList.size / 200.0).toInt())

        return TextMetrics(
            characters = input.length,
            charactersNoSpaces = input.count { !it.isWhitespace() },
            words = wordsList.size,
            uniqueWords = uniqueWords,
            lines = lines,
            paragraphs = paragraphs,
            bytesUtf8 = bytes,
            readingMinutes = readingMinutes
        )
    }

    private fun tokenizeWords(input: String): List<String> {
        if (input.isBlank()) return emptyList()
        val spaced = input
            .replace(Regex("([a-z0-9])([A-Z])"), "$1 $2")
            .replace(Regex("[_\\-]+"), " ")
        return spaced.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }

    fun toCamelCase(input: String): String {
        val tokens = tokenizeWords(input)
        return tokens.mapIndexed { idx, w ->
            val lower = w.lowercase(Locale.US)
            if (idx == 0) lower else lower.replaceFirstChar { it.uppercaseChar() }
        }.joinToString("")
    }

    fun toPascalCase(input: String): String =
        tokenizeWords(input).joinToString("") { w ->
            w.lowercase(Locale.US).replaceFirstChar { it.uppercaseChar() }
        }

    fun toSnakeCase(input: String): String =
        tokenizeWords(input).joinToString("_") { it.lowercase(Locale.US) }

    fun toKebabCase(input: String): String =
        tokenizeWords(input).joinToString("-") { it.lowercase(Locale.US) }

    fun toUpperSnakeCase(input: String): String =
        tokenizeWords(input).joinToString("_") { it.uppercase(Locale.US) }

    fun toTitleCase(input: String): String =
        tokenizeWords(input).joinToString(" ") { w ->
            w.lowercase(Locale.US).replaceFirstChar { it.uppercaseChar() }
        }

    fun encodeBase64(input: String): String {
        val bytes = input.toByteArray(StandardCharsets.UTF_8)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun decodeBase64(input: String): Result<String> {
        return try {
            val decoded = Base64.decode(input.trim(), Base64.DEFAULT)
            Result.success(String(decoded, StandardCharsets.UTF_8))
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("Invalid Base64 string."))
        }
    }

    data class TimestampConversion(
        val epochSeconds: Long,
        val epochMillis: Long,
        val utcIso: String,
        val localReadable: String
    )

    fun fromEpochInput(raw: String): Result<TimestampConversion> {
        val trimmed = raw.trim()
        val parsed = trimmed.toLongOrNull()
            ?: return Result.failure(IllegalArgumentException("Enter a valid numeric Unix timestamp."))
        // Treat >= 12 digits as milliseconds, otherwise seconds
        val millis = if (kotlin.math.abs(parsed) >= 100_000_000_000L) parsed else parsed * 1000L
        val seconds = millis / 1000L
        return Result.success(formatEpochMillis(millis, seconds))
    }

    fun fromIsoDateInput(raw: String): Result<TimestampConversion> {
        val trimmed = raw.trim()
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd"
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    if (pattern.endsWith("'Z'")) {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                }
                val date = fmt.parse(trimmed)
                if (date != null) {
                    val millis = date.time
                    return Result.success(formatEpochMillis(millis, millis / 1000L))
                }
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return Result.failure(IllegalArgumentException("Use YYYY-MM-DD or YYYY-MM-DD HH:mm:ss"))
    }

    private fun formatEpochMillis(millis: Long, seconds: Long): TimestampConversion {
        val date = Date(millis)
        val utcFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val localFmt = SimpleDateFormat("EEE, MMM d, yyyy HH:mm:ss z", Locale.getDefault())
        return TimestampConversion(
            epochSeconds = seconds,
            epochMillis = millis,
            utcIso = utcFmt.format(date),
            localReadable = localFmt.format(date)
        )
    }

    fun rgbToHex(r: Int, g: Int, b: Int): String =
        String.format(Locale.US, "#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))

    fun rgbToHsl(r: Int, g: Int, b: Int): Triple<Int, Int, Int> {
        val rf = r.coerceIn(0, 255) / 255f
        val gf = g.coerceIn(0, 255) / 255f
        val bf = b.coerceIn(0, 255) / 255f
        val maxVal = max(rf, max(gf, bf))
        val minVal = min(rf, min(gf, bf))
        val delta = maxVal - minVal
        val l = (maxVal + minVal) / 2f
        val s = if (delta == 0f) 0f else delta / (1f - kotlin.math.abs(2f * l - 1f))
        val h = when {
            delta == 0f -> 0f
            maxVal == rf -> 60f * (((gf - bf) / delta) % 6f)
            maxVal == gf -> 60f * (((bf - rf) / delta) + 2f)
            else -> 60f * (((rf - gf) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return Triple(h.roundToInt(), (s * 100f).roundToInt(), (l * 100f).roundToInt())
    }

    data class RegexMatchItem(
        val value: String,
        val start: Int,
        val endExclusive: Int
    )

    fun evaluateRegex(
        pattern: String,
        testText: String,
        ignoreCase: Boolean,
        multiline: Boolean,
        dotMatchesAll: Boolean
    ): Result<List<RegexMatchItem>> {
        if (pattern.isEmpty()) return Result.success(emptyList())
        return try {
            val options = buildSet {
                if (ignoreCase) add(RegexOption.IGNORE_CASE)
                if (multiline) add(RegexOption.MULTILINE)
                if (dotMatchesAll) add(RegexOption.DOT_MATCHES_ALL)
            }
            val regex = Regex(pattern, options)
            val matches = regex.findAll(testText).take(200).map { result ->
                RegexMatchItem(
                    value = result.value,
                    start = result.range.first,
                    endExclusive = result.range.last + 1
                )
            }.toList()
            Result.success(matches)
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException(e.message ?: "Invalid regular expression."))
        }
    }
}

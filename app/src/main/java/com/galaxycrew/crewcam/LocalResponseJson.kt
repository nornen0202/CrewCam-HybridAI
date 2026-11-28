package com.galaxycrew.crewcam

import org.json.JSONObject
import org.json.JSONTokener

internal class LocalOutputFailure(val kind: String, message: String, cause: Throwable? = null) :
    IllegalArgumentException(message, cause)

internal object LocalResponseJson {
    private val fenced = Regex("""^`{3}(?:json)?\s*(\{[\s\S]*\})\s*`{3}$""", RegexOption.IGNORE_CASE)
    private val fencedList = Regex("""^`{3}(?:json)?\s*(\[[\s\S]*\])\s*`{3}$""", RegexOption.IGNORE_CASE)
    private const val JSON_WHITESPACE = " \t\r\n"

    fun unwrap(text: String): String = fenced.matchEntire(text)?.groupValues?.get(1) ?: text

    fun unwrapLocalFrame(text: String): String {
        val trimmed = text.trim { it in JSON_WHITESPACE }
        val payload = fencedList.matchEntire(trimmed)?.groupValues?.get(1) ?: unwrap(trimmed)
        if (!payload.startsWith('[') || !payload.endsWith(']')) return payload
        val member = payload.substring(1, payload.lastIndex).trim { it in JSON_WHITESPACE }
        // The field reader must see the original keys before an array decoder could overwrite duplicates.
        return if (member.startsWith('{') && member.endsWith('}')) member else payload
    }

    /** Schema failures are reported before an observation can reach the crew. */
    fun <T> contract(block: () -> T): T = try { block() } catch (error: Exception) {
        throw when (error) {
            is LocalOutputFailure -> error
            is IllegalArgumentException, is org.json.JSONException -> LocalOutputFailure("INVALID_CONTRACT",
                "모델 응답의 필드·값을 확인하지 못해 배포하지 않았습니다. 같은 장면으로 다시 분석해주세요.", error)
            else -> error
        }
    }
    fun parse(text: String): JSONObject {
        try {
            if (text.isBlank()) throw LocalOutputFailure("EMPTY_RESPONSE", "The model returned no text.")
            require(text.length <= 16_000 && '\u0000' !in text)
            val reader = JSONTokener(text)
            require(reader.nextClean() == '{')
            val value = JSONObject()
            var next = reader.nextClean()
            while (next != '}') {
                require(next == '"')
                val key = reader.nextString(next)
                if (value.has(key)) throw LocalOutputFailure("DUPLICATE_FIELD", "The model repeated a response field.")
                require(reader.nextClean() == ':')
                value.put(key, reader.nextValue())
                next = reader.nextClean()
                if (next != '}') {
                    require(next == ',')
                    next = reader.nextClean()
                    require(next == '"')
                }
            }
            while (reader.more()) require(reader.next() in JSON_WHITESPACE)
            return value
        } catch (error: LocalOutputFailure) {
            throw error
        } catch (error: Exception) {
            throw LocalOutputFailure("MALFORMED_JSON",
                "모델 응답을 완성하지 못해 배포하지 않았습니다. 같은 장면을 유지하고 다시 분석해주세요.", error)
        }
    }
}

package me.shedaniel.discordrpc.discord

import java.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import me.shedaniel.discordrpc.net.Http

/**
 * The client a token was created by, as Discord saw it: the browser's User-Agent and the web client's
 * `X-Super-Properties` (base64 JSON). Discord invalidates a user token when it is later presented by a
 * different client (notably a different `browser` field), so REST calls and the gateway IDENTIFY must
 * reuse exactly this identity.
 */
@Serializable
data class ClientIdentity(val userAgent: String, val superProperties: String) {

    /** The decoded super properties, used as the gateway IDENTIFY `properties`. */
    fun properties(): JsonObject = decode(superProperties) ?: fallbackProperties(userAgent)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** What the Discord web client reports for our login WebView's UA; used when nothing was captured. */
        val FALLBACK: ClientIdentity by lazy { of(Http.BROWSER_USER_AGENT, fallbackProperties(Http.BROWSER_USER_AGENT)) }

        fun of(userAgent: String, properties: JsonObject) =
            ClientIdentity(userAgent, Base64.getEncoder().encodeToString(properties.toString().encodeToByteArray()))

        /** Parses a captured `X-Super-Properties` header; null unless it is a JSON object with a browser. */
        fun fromHeader(userAgent: String, header: String?): ClientIdentity? {
            val h = header?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            val props = decode(h) ?: return null
            if ((props["browser"] as? JsonPrimitive)?.content.isNullOrBlank()) return null
            val ua = (props["browser_user_agent"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() } ?: userAgent
            return ClientIdentity(ua, h)
        }

        private fun decode(b64: String): JsonObject? = runCatching {
            json.parseToJsonElement(Base64.getDecoder().decode(b64.trim()).decodeToString()).jsonObject
        }.getOrNull()

        /** Mirrors the web client's own detection for an Android Chrome UA. */
        internal fun fallbackProperties(ua: String): JsonObject {
            val chrome = Regex("Chrome/([\\d.]+)").find(ua)?.groupValues?.get(1) ?: ""
            val android = Regex("Android ([\\d.]+)").find(ua)?.groupValues?.get(1) ?: ""
            return buildJsonObject {
                put("os", "Android")
                put("browser", "Android Chrome")
                put("device", "")
                put("system_locale", java.util.Locale.getDefault().toLanguageTag())
                put("has_client_mods", false)
                put("browser_user_agent", ua)
                put("browser_version", chrome)
                put("os_version", android)
                put("referrer", "")
                put("referring_domain", "")
                put("referrer_current", "")
                put("referring_domain_current", "")
                put("release_channel", "stable")
                put("client_event_source", kotlinx.serialization.json.JsonNull)
            }
        }
    }
}

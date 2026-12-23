package me.shedaniel.discordrpc.discord

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Base64

class ClientIdentityTest {
    private fun b64(s: String) = Base64.getEncoder().encodeToString(s.encodeToByteArray())

    @Test
    fun capturedHeaderIsUsedVerbatim() {
        val header = b64("""{"os":"Android","browser":"Android Chrome","browser_user_agent":"UA/1","client_build_number":123}""")
        val id = ClientIdentity.fromHeader("ignored", header)!!
        assertEquals("UA/1", id.userAgent)
        assertEquals(header, id.superProperties)
        assertEquals("Android Chrome", id.properties()["browser"]!!.jsonPrimitive.content)
        assertEquals(123, id.properties()["client_build_number"]!!.jsonPrimitive.content.toInt())
    }

    @Test
    fun junkHeadersAreIgnored() {
        assertNull(ClientIdentity.fromHeader("ua", null))
        assertNull(ClientIdentity.fromHeader("ua", "not base64 !!"))
        assertNull(ClientIdentity.fromHeader("ua", b64("[1,2]")))
        assertNull(ClientIdentity.fromHeader("ua", b64("""{"os":"Android"}""")))
    }

    @Test
    fun fallbackLooksLikeTheLoginWebView() {
        val p = ClientIdentity.fallbackProperties("Mozilla/5.0 (Linux; Android 15; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/142.0.0.0 Mobile Safari/537.36")
        assertEquals("Android Chrome", p["browser"]!!.jsonPrimitive.content)
        assertEquals("Android", p["os"]!!.jsonPrimitive.content)
        assertEquals("142.0.0.0", p["browser_version"]!!.jsonPrimitive.content)
        assertEquals("15", p["os_version"]!!.jsonPrimitive.content)
        // Round-trips through the stored header form.
        val id = ClientIdentity.of("ua", buildJsonObject { put("browser", "X") })
        assertEquals("X", id.properties()["browser"]!!.jsonPrimitive.content)
    }
}

package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.data.network.ProxyClient
import com.aleksekhhin.lovence.domain.portrait.PortraitSketchServiceImpl
import com.aleksekhhin.lovence.domain.portrait.SketchFailedException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

/**
 * One drawing is one paid request, so what the service does with each of the queue's answers is
 * worth pinning: when it gives up (and the screen offers "try again"), and when it must not —
 * a dropped status poll is not a reason to throw a paid drawing away.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PortraitSketchServiceTest {
    private fun obj(json: String) = Json.parseToJsonElement(json).jsonObject

    /** Answers `queue/status` from [statuses] in order (the last one repeats); a `null` entry is a network error. */
    private inner class FakeProxy(private val statuses: List<String?>, private val result: String, private val submit: String? = """{"request_id":"r1","status":"queued"}""") : ProxyClient {
        val calls = mutableListOf<String>()
        private var polls = 0
        override suspend fun post(path: String, body: JsonObject): JsonObject {
            calls += "POST $path"
            return obj(submit ?: throw IOException("offline"))
        }
        override suspend fun get(path: String): JsonObject {
            calls += "GET $path"
            if (path.startsWith("queue/result")) return obj(result)
            val status = statuses[minOf(polls++, statuses.lastIndex)] ?: throw IOException("blip")
            return obj("""{"request_id":"r1","status":"$status"}""")
        }
    }

    private val picture = byteArrayOf(1, 2, 3)
    private fun service(proxy: ProxyClient) = PortraitSketchServiceImpl(proxy, download = { url: String -> assertEquals("https://v3b.fal.media/x.jpg", url); picture })
    private val withImage = """{"images":[{"url":"https://v3b.fal.media/x.jpg"}]}"""

    private suspend fun failure(block: suspend () -> Unit): Throwable = try { block(); fail("expected a failure"); error("unreachable") } catch (e: AssertionError) { throw e } catch (e: Throwable) { e }

    @Test fun `submit, wait, fetch the result, download the picture`() = runTest {
        val proxy = FakeProxy(listOf("queued", "in_progress", "completed"), withImage)
        assertArrayEquals(picture, service(proxy).draw("p", "fal-ai/nano-banana-2"))
        assertEquals(listOf("POST queue/submit", "GET queue/status/r1", "GET queue/status/r1", "GET queue/status/r1", "GET queue/result/r1"), proxy.calls)
        assertEquals(4_000L, currentTime)   // two waits of two seconds between three polls
    }

    @Test fun `a result with words and no picture is a failed drawing`() = runTest {
        val e = failure { service(FakeProxy(listOf("completed"), """{"images":[],"description":"I can't draw that"}""")).draw("p", "m") }
        assertTrue(e is SketchFailedException)
    }

    @Test fun `a drawing the queue failed is a failed drawing`() = runTest {
        assertTrue(failure { service(FakeProxy(listOf("in_progress", "failed"), withImage)).draw("p", "m") } is SketchFailedException)
    }

    @Test fun `a dropped status poll does not throw the paid drawing away`() = runTest {
        val proxy = FakeProxy(listOf("queued", null, null, "completed"), withImage)
        assertArrayEquals(picture, service(proxy).draw("p", "m"))
    }

    @Test fun `a drawing that never finishes is given ninety seconds`() = runTest {
        val e = failure { service(FakeProxy(listOf("in_progress"), withImage)).draw("p", "m") }
        assertTrue(e is SketchFailedException)
        assertEquals(90_000L, currentTime)
    }

    @Test fun `no network at the start is a failure, not a hang`() = runTest {
        val proxy = FakeProxy(listOf("completed"), withImage, submit = null)
        assertTrue(failure { service(proxy).draw("p", "m") } is IOException)
        assertEquals(listOf("POST queue/submit"), proxy.calls)
    }
}

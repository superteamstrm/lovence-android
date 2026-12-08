package com.aleksekhhin.lovence.domain

import com.aleksekhhin.lovence.domain.adapty.parseGeneralConfig
import com.aleksekhhin.lovence.domain.portrait.Archetype
import com.aleksekhhin.lovence.domain.portrait.PortraitSketch
import com.aleksekhhin.lovence.domain.portrait.PortraitSubject
import com.aleksekhhin.lovence.domain.portrait.SketchStatus
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Future Love sketch: what the model is asked for, and what its queue answers mean. The
 * prompt is iOS's word for word (`PortraitSketch.swift`) — the two apps must draw the same thing —
 * and the queue's answers come from outside, so the odd ones are pinned here.
 */
class PortraitSketchTest {
    private fun obj(json: String) = Json.parseToJsonElement(json).jsonObject

    @Test fun `the prompt names who is drawn`() {
        fun subject(s: PortraitSubject) = PortraitSketch.prompt(Archetype.SteadyAnchor, null, s)
        assertTrue(subject(PortraitSubject.Man).startsWith("A hand-drawn pencil sketch portrait of an adult man, head and shoulders"))
        assertTrue(subject(PortraitSubject.Woman).contains("portrait of an adult woman,"))
        assertTrue(subject(PortraitSubject.Androgynous).contains("portrait of an adult androgynous person,"))
    }

    @Test fun `the archetype sets the mood and the energy answer the expression`() {
        val prompt = PortraitSketch.prompt(Archetype.WarmConfidant, "warmCaring", PortraitSubject.Woman)
        assertTrue(prompt.contains("three-quarter view. warm kind eyes and an open, attentive expression, head slightly tilted as if really listening; a caring warmth in the face. Graphite on warm cream paper"))
        assertTrue(prompt.endsWith("An imagined person, not a real or famous individual. No text, letters, signature, frame or watermark."))
    }

    @Test fun `an unknown energy answer leaves the mood alone`() {
        val prompt = PortraitSketch.prompt(Archetype.CuriousExplorer, "somethingNew", PortraitSubject.Man)
        assertTrue(prompt.contains("lively playful energy. Graphite"))
        assertFalse(prompt.contains(";"))
    }

    @Test fun `the image is sized the way the model family expects`() {
        val nano = PortraitSketch.input("p", "fal-ai/nano-banana-2")
        assertEquals("3:4", nano["aspect_ratio"]?.jsonPrimitive?.content)
        assertNull(nano["image_size"])
        assertEquals("jpeg", nano["output_format"]?.jsonPrimitive?.content)
        assertEquals("1", nano["num_images"]?.jsonPrimitive?.content)
        val flux = PortraitSketch.input("p", "fal-ai/flux/dev")
        assertEquals("portrait_4_3", flux["image_size"]?.jsonPrimitive?.content)
        assertNull(flux["aspect_ratio"])
    }

    @Test fun `the submit body is what the proxy's queue takes`() {
        val body = PortraitSketch.submitBody("a prompt", "fal-ai/nano-banana-2")
        assertEquals("fal", body["provider"]?.jsonPrimitive?.content)
        assertEquals("fal-ai/nano-banana-2", body["model"]?.jsonPrimitive?.content)
        assertEquals("a prompt", body["input"]?.jsonObject?.get("prompt")?.jsonPrimitive?.content)
    }

    @Test fun `queue statuses are read whatever their case, and anything else keeps waiting`() {
        assertEquals(SketchStatus.Queued, PortraitSketch.status(obj("""{"status":"queued"}""")))
        assertEquals(SketchStatus.InProgress, PortraitSketch.status(obj("""{"status":"IN_PROGRESS"}""")))
        assertEquals(SketchStatus.Completed, PortraitSketch.status(obj("""{"status":"completed"}""")))
        assertEquals(SketchStatus.Failed, PortraitSketch.status(obj("""{"status":"failed"}""")))
        assertEquals(SketchStatus.Unknown, PortraitSketch.status(obj("""{"status":"paused"}""")))
        assertEquals(SketchStatus.Unknown, PortraitSketch.status(obj("""{}""")))
    }

    @Test fun `a result without a picture is no picture`() {
        assertEquals("https://v3b.fal.media/x.jpg", PortraitSketch.imageUrl(obj("""{"images":[{"url":"https://v3b.fal.media/x.jpg","width":896}],"description":""}""")))
        // The model can answer with words and no image (a refusal).
        assertNull(PortraitSketch.imageUrl(obj("""{"images":[],"description":"I can't draw that"}""")))
        assertNull(PortraitSketch.imageUrl(obj("""{"description":"nothing"}""")))
        assertNull(PortraitSketch.imageUrl(obj("""{"images":[{"url":"ftp://elsewhere/x.jpg"}]}""")))
    }

    @Test fun `the model comes from the config, and is blank when the config does not name one`() {
        assertEquals("fal-ai/flux/dev", parseGeneralConfig("""{"portrait_model":" fal-ai/flux/dev "}""").portraitModel)
        assertEquals("", parseGeneralConfig("""{"review":{"free_access":true}}""").portraitModel)
    }
}

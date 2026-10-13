package com.aleksekhhin.lovence.data.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Downscales and JPEG-compresses a photo so its base64 payload fits the backend's limits (API.md: 5 MiB per
 * image, 4 MiB base64 total). Same ladder as iOS `LovenceImageEncoder`: the total is the binding limit, so the
 * byte budget is split evenly across the images of one request.
 */
class ImageEncoder(private val context: Context) {
    fun load(uri: Uri): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val sample = generateSequence(1) { it * 2 }.first { max(bounds.outWidth, bounds.outHeight) / it <= MAX_DIMENSIONS.first() * 2 }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
    }.getOrNull()

    fun encode(bitmap: Bitmap, imageCount: Int): EncodedImage {
        val budget = TOTAL_RAW_BYTE_BUDGET / max(imageCount, 1)
        var last: ByteArray? = null
        for (maxDim in MAX_DIMENSIONS) {
            val scaled = resized(bitmap, maxDim)
            for (q in QUALITY_STEPS) {
                val out = ByteArrayOutputStream().also { scaled.compress(Bitmap.CompressFormat.JPEG, q, it) }.toByteArray()
                last = out
                if (out.size <= budget) return EncodedImage(out)
            }
        }
        return EncodedImage(last!!)   // still over budget: the backend's 413 is the clearer signal than a silent drop
    }

    private fun resized(b: Bitmap, maxDim: Int): Bitmap {
        val longest = max(b.width, b.height)
        if (longest <= maxDim) return b
        val s = maxDim / longest.toFloat()
        return Bitmap.createScaledBitmap(b, (b.width * s).toInt().coerceAtLeast(1), (b.height * s).toInt().coerceAtLeast(1), true)
    }

    private companion object {
        val TOTAL_RAW_BYTE_BUDGET = (4 * 1024 * 1024 * 3 / 4 * 0.9).toInt()
        val MAX_DIMENSIONS = listOf(2048, 1600, 1200, 900)
        val QUALITY_STEPS = listOf(80, 65, 50, 35)
    }
}

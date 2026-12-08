package com.aleksekhhin.lovence.modules.portrait

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Saves the sketch to the device gallery, in `Pictures/Lovence`. On Android 10+ MediaStore needs
 * no permission for an app's own image; below it the caller has asked for
 * `WRITE_EXTERNAL_STORAGE` first. Returns whether the picture is there.
 */
internal suspend fun saveSketch(context: Context, image: Bitmap): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val scoped = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "lovence-portrait-${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, MIME)
            if (scoped) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Lovence")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
        // Any way this goes wrong — no stream, a failed write, an exception — the half-made row is removed.
        val written = runCatching { resolver.openOutputStream(uri)?.use { image.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) } == true }.getOrDefault(false)
        if (!written) { resolver.delete(uri, null, null); return@runCatching false }
        if (scoped) resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        true
    }.getOrDefault(false)
}

/** Shares the sketch with [caption] through the system sheet. The file lives in the cache and is overwritten each time. */
internal suspend fun shareSketch(context: Context, image: Bitmap, caption: String) {
    val uri = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(context.cacheDir, "shared").apply { mkdirs() }.resolve("lovence-portrait.jpg")
            file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, QUALITY, it) }
            FileProvider.getUriForFile(context, context.packageName + ".files", file)
        }.getOrNull()
    } ?: return
    val send = Intent(Intent.ACTION_SEND).apply {
        type = MIME
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, caption)
        clipData = ClipData.newRawUri(null, uri)   // the chooser's preview reads the grant from here
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(send, null)) }
}

private const val MIME = "image/jpeg"
private const val QUALITY = 95

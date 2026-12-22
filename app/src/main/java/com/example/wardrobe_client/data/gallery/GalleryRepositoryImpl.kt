package com.example.wardrobe_client.data.gallery

import coil.request.ErrorResult
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.res.ResourcesCompat
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.wardrobe_client.R
import com.example.wardrobe_client.data.remote.error.safeCall
import com.example.wardrobe_client.domain.repository.GalleryRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GalleryRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : GalleryRepository {

    override suspend fun saveOutfitPhoto(coverUrl: String): Result<Unit> = safeCall {
        val cover = loadBitmap(coverUrl)
        val photo = withContext(Dispatchers.Default) { composePhoto(cover) }
        withContext(Dispatchers.IO) { writeToGallery(photo) }
        photo.recycle()
    }

    private suspend fun loadBitmap(url: String): Bitmap {
        val request = ImageRequest.Builder(context)
            .data(url)
            .allowHardware(false)
            .build()
        return when (val result = context.imageLoader.execute(request)) {
            is SuccessResult -> (result.drawable as? BitmapDrawable)?.bitmap
                ?: throw IllegalStateException("Cover is not a bitmap")
            is ErrorResult -> throw result.throwable
        }
    }

    private fun composePhoto(cover: Bitmap): Bitmap {
        val photo = Bitmap.createBitmap(PHOTO_SIZE, PHOTO_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(photo)
        canvas.drawColor(BACKGROUND_COLOR)

        val available = PHOTO_SIZE - CONTENT_PADDING * 2f
        val scale = minOf(available / cover.width, available / cover.height)
        val width = cover.width * scale
        val height = cover.height * scale
        val left = (PHOTO_SIZE - width) / 2f
        val top = (PHOTO_SIZE - height) / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(cover, null, RectF(left, top, left + width, top + height), paint)

        drawWatermark(canvas)
        return photo
    }

    private fun drawWatermark(canvas: Canvas) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WATERMARK_TEXT_COLOR
            textSize = WATERMARK_TEXT_SIZE
            letterSpacing = WATERMARK_LETTER_SPACING
            typeface = ResourcesCompat.getFont(context, R.font.yauzatygra)
            textAlign = Paint.Align.CENTER
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = WATERMARK_LINE_COLOR
            strokeWidth = WATERMARK_LINE_WIDTH
        }
        val bounds = Rect()
        textPaint.getTextBounds(WATERMARK_TEXT, 0, WATERMARK_TEXT.length, bounds)
        val textWidth = textPaint.measureText(WATERMARK_TEXT)
        val centerX = PHOTO_SIZE / 2f
        val baseline = PHOTO_SIZE - WATERMARK_MARGIN - bounds.bottom.toFloat()
        val lineY = baseline - bounds.height() / 2f - bounds.bottom
        canvas.drawText(WATERMARK_TEXT, centerX, baseline, textPaint)

        val textLeft = centerX - textWidth / 2f - WATERMARK_LINE_GAP
        val textRight = centerX + textWidth / 2f + WATERMARK_LINE_GAP
        canvas.drawLine(CONTENT_PADDING.toFloat(), lineY, textLeft, lineY, linePaint)
        canvas.drawLine(textRight, lineY, PHOTO_SIZE - CONTENT_PADDING.toFloat(), lineY, linePaint)
    }

    private fun writeToGallery(photo: Bitmap) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "shugai_outfit_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM_NAME")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Unable to create gallery entry")
        try {
            resolver.openOutputStream(uri)?.use { stream ->
                if (!photo.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)) {
                    throw IllegalStateException("Unable to encode photo")
                }
            } ?: throw IllegalStateException("Unable to open gallery entry")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    private companion object {
        const val PHOTO_SIZE = 1080
        const val CONTENT_PADDING = 90
        const val JPEG_QUALITY = 95
        const val ALBUM_NAME = "Shugai"
        const val WATERMARK_TEXT = "SHUGAI"
        const val WATERMARK_TEXT_SIZE = 40f
        const val WATERMARK_LETTER_SPACING = 0.25f
        const val WATERMARK_MARGIN = 48
        const val WATERMARK_TEXT_COLOR = 0x80003A86.toInt()
        const val WATERMARK_LINE_COLOR = 0x40003A86
        const val WATERMARK_LINE_WIDTH = 2f
        const val WATERMARK_LINE_GAP = 28f
        const val BACKGROUND_COLOR = 0xFFF2F2F2.toInt()
    }
}

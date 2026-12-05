package com.example.ui.apps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.media.ExifInterface
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

enum class KidCameraFilter(val id: String, val emoji: String) {
    NONE("none", "📷"),
    CAT("cat", "🐱"),
    PUPPY("puppy", "🐶"),
    BUNNY("bunny", "🐰"),
    FLOWERS("flowers", "🌸"),
    STAR_CROWN("star_crown", "👑"),
    FUN_GLASSES("glasses", "🕶️")
}

/**
 * Draws playful kid-safe AR-style face filters (Cat, Puppy, Bunny, Flower Crown, Star Crown, Fun Glasses)
 * identically on both live camera preview and captured photo bitmaps.
 */
fun drawKidFilterOnCanvas(
    canvas: Canvas,
    width: Float,
    height: Float,
    filter: KidCameraFilter
) {
    if (filter == KidCameraFilter.NONE) return

    val cx = width * 0.5f
    val faceW = minOf(width, height) * 0.54f
    val faceCy = height * 0.48f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    when (filter) {
        KidCameraFilter.NONE -> Unit

        KidCameraFilter.CAT -> {
            val earBaseY = faceCy - faceW * 0.42f
            val earTipY = faceCy - faceW * 0.96f
            // Left & Right Cat Ears
            listOf(-1f, 1f).forEach { dir ->
                val outerX = cx + dir * faceW * 0.54f
                val innerX = cx + dir * faceW * 0.14f
                val tipX = cx + dir * faceW * 0.48f
                val outerPath = Path().apply {
                    moveTo(innerX, earBaseY)
                    lineTo(tipX, earTipY)
                    lineTo(outerX, earBaseY + faceW * 0.18f)
                    close()
                }
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#38BDF8")
                canvas.drawPath(outerPath, paint)

                paint.style = Paint.Style.STROKE
                paint.strokeWidth = faceW * 0.03f
                paint.color = Color.WHITE
                canvas.drawPath(outerPath, paint)

                val innerPath = Path().apply {
                    moveTo(cx + dir * faceW * 0.21f, earBaseY + faceW * 0.03f)
                    lineTo(cx + dir * faceW * 0.44f, earTipY + faceW * 0.14f)
                    lineTo(cx + dir * faceW * 0.46f, earBaseY + faceW * 0.15f)
                    close()
                }
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#FF8FAB")
                canvas.drawPath(innerPath, paint)
            }

            // Cute pink cat nose
            val noseY = faceCy + faceW * 0.10f
            val nosePath = Path().apply {
                moveTo(cx - faceW * 0.09f, noseY - faceW * 0.04f)
                lineTo(cx + faceW * 0.09f, noseY - faceW * 0.04f)
                lineTo(cx, noseY + faceW * 0.07f)
                close()
            }
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#FF5C8A")
            canvas.drawPath(nosePath, paint)

            // Whiskers
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = faceW * 0.022f
            paint.strokeCap = Paint.Cap.ROUND
            paint.color = Color.WHITE
            listOf(-1f, 1f).forEach { dir ->
                listOf(-0.07f, 0.0f, 0.07f).forEach { tilt ->
                    canvas.drawLine(
                        cx + dir * faceW * 0.22f,
                        noseY + tilt * faceW * 0.8f,
                        cx + dir * faceW * 0.62f,
                        noseY + tilt * faceW * 2.2f,
                        paint
                    )
                }
            }
        }

        KidCameraFilter.PUPPY -> {
            // Floppy caramel ears
            listOf(-1f, 1f).forEach { dir ->
                canvas.save()
                val pivotX = cx + dir * faceW * 0.56f
                val pivotY = faceCy - faceW * 0.36f
                canvas.rotate(dir * 18f, pivotX, pivotY)
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#B45309")
                val earRect = RectF(
                    pivotX - faceW * 0.22f,
                    pivotY - faceW * 0.14f,
                    pivotX + faceW * 0.22f,
                    pivotY + faceW * 0.65f
                )
                canvas.drawOval(earRect, paint)
                paint.color = Color.parseColor("#F59E0B")
                val innerRect = RectF(
                    pivotX - faceW * 0.14f,
                    pivotY,
                    pivotX + faceW * 0.14f,
                    pivotY + faceW * 0.52f
                )
                canvas.drawOval(innerRect, paint)
                canvas.restore()
            }

            // Cute dark nose & playful pink tongue
            val noseY = faceCy + faceW * 0.10f
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#1E293B")
            canvas.drawOval(
                RectF(cx - faceW * 0.11f, noseY - faceW * 0.06f, cx + faceW * 0.11f, noseY + faceW * 0.07f),
                paint
            )
            paint.color = Color.parseColor("#FB7185")
            canvas.drawRoundRect(
                RectF(cx - faceW * 0.08f, noseY + faceW * 0.10f, cx + faceW * 0.08f, noseY + faceW * 0.30f),
                faceW * 0.08f,
                faceW * 0.08f,
                paint
            )
        }

        KidCameraFilter.BUNNY -> {
            // Tall bunny ears
            listOf(-1f, 1f).forEach { dir ->
                canvas.save()
                val ex = cx + dir * faceW * 0.26f
                val ey = faceCy - faceW * 0.80f
                canvas.rotate(dir * 10f, ex, ey + faceW * 0.35f)
                paint.style = Paint.Style.FILL
                paint.color = Color.WHITE
                canvas.drawOval(
                    RectF(ex - faceW * 0.14f, ey - faceW * 0.42f, ex + faceW * 0.14f, ey + faceW * 0.42f),
                    paint
                )
                paint.color = Color.parseColor("#F9A8D4")
                canvas.drawOval(
                    RectF(ex - faceW * 0.08f, ey - faceW * 0.30f, ex + faceW * 0.08f, ey + faceW * 0.32f),
                    paint
                )
                canvas.restore()
            }
            // Rosy cheeks & pink nose
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(145, 255, 130, 170)
            canvas.drawOval(
                RectF(cx - faceW * 0.46f, faceCy + faceW * 0.04f, cx - faceW * 0.22f, faceCy + faceW * 0.18f),
                paint
            )
            canvas.drawOval(
                RectF(cx + faceW * 0.22f, faceCy + faceW * 0.04f, cx + faceW * 0.46f, faceCy + faceW * 0.18f),
                paint
            )
            paint.color = Color.parseColor("#F43F5E")
            canvas.drawCircle(cx, faceCy + faceW * 0.09f, faceW * 0.075f, paint)
        }

        KidCameraFilter.FLOWERS -> {
            // Lush flower crown arc across forehead
            val crownCenterY = faceCy - faceW * 0.42f
            val flowerColors = listOf(
                Color.parseColor("#FF6B8B"),
                Color.parseColor("#FFD54F"),
                Color.parseColor("#C084FC"),
                Color.parseColor("#FB7185"),
                Color.parseColor("#38BDF8"),
                Color.parseColor("#FBBF24"),
                Color.parseColor("#EC4899")
            )
            val count = 7
            for (i in 0 until count) {
                val t = (i / (count - 1).toFloat()) * 2f - 1f // -1..1
                val fx = cx + t * faceW * 0.56f
                val fy = crownCenterY + (t * t) * faceW * 0.16f
                // Leaves behind flower
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#34D399")
                canvas.drawCircle(fx - faceW * 0.06f, fy + faceW * 0.03f, faceW * 0.06f, paint)
                canvas.drawCircle(fx + faceW * 0.06f, fy + faceW * 0.03f, faceW * 0.06f, paint)

                // Petals
                val petalColor = flowerColors[i % flowerColors.size]
                paint.color = petalColor
                val petalR = faceW * 0.065f
                for (p in 0 until 5) {
                    val angle = Math.toRadians((p * 72).toDouble())
                    val px = fx + (faceW * 0.065f * cos(angle)).toFloat()
                    val py = fy + (faceW * 0.065f * sin(angle)).toFloat()
                    canvas.drawCircle(px, py, petalR, paint)
                }
                // Flower center
                paint.color = Color.parseColor("#FEF08A")
                canvas.drawCircle(fx, fy, faceW * 0.045f, paint)
            }
        }

        KidCameraFilter.STAR_CROWN -> {
            val baseY = faceCy - faceW * 0.46f
            val crownPath = Path().apply {
                moveTo(cx - faceW * 0.40f, baseY)
                lineTo(cx - faceW * 0.48f, baseY - faceW * 0.34f)
                lineTo(cx - faceW * 0.22f, baseY - faceW * 0.16f)
                lineTo(cx, baseY - faceW * 0.46f)
                lineTo(cx + faceW * 0.22f, baseY - faceW * 0.16f)
                lineTo(cx + faceW * 0.48f, baseY - faceW * 0.34f)
                lineTo(cx + faceW * 0.40f, baseY)
                close()
            }
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#FFD54F")
            canvas.drawPath(crownPath, paint)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = faceW * 0.028f
            paint.color = Color.parseColor("#D97706")
            canvas.drawPath(crownPath, paint)

            // Crown Jewels
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#38BDF8")
            canvas.drawCircle(cx, baseY - faceW * 0.14f, faceW * 0.055f, paint)
            paint.color = Color.parseColor("#F43F5E")
            canvas.drawCircle(cx - faceW * 0.24f, baseY - faceW * 0.10f, faceW * 0.042f, paint)
            canvas.drawCircle(cx + faceW * 0.24f, baseY - faceW * 0.10f, faceW * 0.042f, paint)
        }

        KidCameraFilter.FUN_GLASSES -> {
            val eyeY = faceCy - faceW * 0.12f
            val lensW = faceW * 0.30f
            val lensH = faceW * 0.20f

            // Bridge & frames
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#0EA5E9")
            canvas.drawRoundRect(
                RectF(cx - faceW * 0.42f, eyeY - lensH * 0.5f, cx - faceW * 0.06f, eyeY + lensH * 0.5f),
                faceW * 0.09f, faceW * 0.09f, paint
            )
            canvas.drawRoundRect(
                RectF(cx + faceW * 0.06f, eyeY - lensH * 0.5f, cx + faceW * 0.42f, eyeY + lensH * 0.5f),
                faceW * 0.09f, faceW * 0.09f, paint
            )
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = faceW * 0.035f
            paint.color = Color.parseColor("#FFD54F")
            canvas.drawLine(cx - faceW * 0.07f, eyeY - lensH * 0.15f, cx + faceW * 0.07f, eyeY - lensH * 0.15f, paint)
            canvas.drawRoundRect(
                RectF(cx - faceW * 0.42f, eyeY - lensH * 0.5f, cx - faceW * 0.06f, eyeY + lensH * 0.5f),
                faceW * 0.09f, faceW * 0.09f, paint
            )
            canvas.drawRoundRect(
                RectF(cx + faceW * 0.06f, eyeY - lensH * 0.5f, cx + faceW * 0.42f, eyeY + lensH * 0.5f),
                faceW * 0.09f, faceW * 0.09f, paint
            )
            // Glossy shine lines
            paint.color = Color.argb(180, 255, 255, 255)
            paint.strokeWidth = faceW * 0.022f
            canvas.drawLine(cx - faceW * 0.34f, eyeY - lensH * 0.25f, cx - faceW * 0.24f, eyeY + lensH * 0.20f, paint)
            canvas.drawLine(cx + faceW * 0.14f, eyeY - lensH * 0.25f, cx + faceW * 0.24f, eyeY + lensH * 0.20f, paint)
        }
    }
}

/**
 * Decodes the captured JPEG, applies EXIF orientation (and front-camera mirror), draws the active
 * kid filter cleanly on top, and saves the final JPEG back to disk.
 */
fun bakeFilterIntoPhotoFile(
    photoFile: File,
    filter: KidCameraFilter,
    isFrontCamera: Boolean
) {
    if (filter == KidCameraFilter.NONE && !isFrontCamera) return
    runCatching {
        val exif = ExifInterface(photoFile.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        val rawBitmap = BitmapFactory.decodeFile(photoFile.absolutePath) ?: return
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }
        if (isFrontCamera) {
            matrix.postScale(-1f, 1f)
        }
        val transformed = Bitmap.createBitmap(
            rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true
        )
        if (transformed !== rawBitmap) rawBitmap.recycle()

        val mutable = transformed.copy(Bitmap.Config.ARGB_8888, true)
        transformed.recycle()
        if (filter != KidCameraFilter.NONE) {
            val canvas = Canvas(mutable)
            drawKidFilterOnCanvas(canvas, mutable.width.toFloat(), mutable.height.toFloat(), filter)
        }
        FileOutputStream(photoFile).use { out ->
            mutable.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        mutable.recycle()
    }
}

package com.example.e_campus

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import java.io.File
import java.io.FileOutputStream

/**
 * Çizim aracı (Draw) için yardımcı sınıf.
 * Kullanıcının Canvas üzerinde çizdiği yolları (DrawPath) gerçek bir PNG görseline dönüştürür.
 * Bu sayede çizimler sunucu veya yerel depolama fark etmeksizin gönderilerde doğrudan gösterilir.
 */
object DrawingUtils {

    /**
     * Çizim yollarını 800x500 boyutlarında yüksek kaliteli bir PNG dosyasına kaydeder.
     * @return Görselin file:// URI'si (örn. file:///data/user/0/.../drawings/draw_123.png)
     */
    fun saveDrawingToBitmapFile(context: Context, paths: List<DrawPath>): String {
        if (paths.isEmpty()) return ""

        // 1. Çizimin sınırlarını (bounding box) hesapla
        var minX = Float.MAX_VALUE
        var maxX = Float.MIN_VALUE
        var minY = Float.MAX_VALUE
        var maxY = Float.MIN_VALUE

        for (path in paths) {
            for (pt in path.points) {
                if (pt.x < minX) minX = pt.x
                if (pt.x > maxX) maxX = pt.x
                if (pt.y < minY) minY = pt.y
                if (pt.y > maxY) maxY = pt.y
            }
        }

        if (minX == Float.MAX_VALUE || maxX == Float.MIN_VALUE) return ""

        val drawWidth = (maxX - minX).coerceAtLeast(10f)
        val drawHeight = (maxY - minY).coerceAtLeast(10f)

        // Hedef görsel boyutları (Standart 800x500 kart boyutu)
        val targetWidth = 800
        val targetHeight = 500
        val padding = 50f

        val scaleX = (targetWidth - padding * 2) / drawWidth
        val scaleY = (targetHeight - padding * 2) / drawHeight
        val scale = minOf(scaleX, scaleY).coerceIn(0.1f, 5.0f)

        val offsetX = (targetWidth - drawWidth * scale) / 2f - minX * scale
        val offsetY = (targetHeight - drawHeight * scale) / 2f - minY * scale

        // 2. Bitmap ve Canvas oluştur (Temiz beyaz zemin)
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(AndroidColor.WHITE)

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }

        val fillPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        // 3. Kullanıcının çizdiği yolları Canvas'a çiz
        for (path in paths) {
            val a = (path.color.alpha * 255).toInt()
            val r = (path.color.red * 255).toInt()
            val g = (path.color.green * 255).toInt()
            val b = (path.color.blue * 255).toInt()

            val colorInt = AndroidColor.argb(a, r, g, b)
            paint.color = colorInt
            fillPaint.color = colorInt
            paint.strokeWidth = (path.strokeWidth * scale).coerceAtLeast(2.5f)

            if (path.points.size == 1) {
                val pt = path.points[0]
                canvas.drawCircle(
                    pt.x * scale + offsetX,
                    pt.y * scale + offsetY,
                    paint.strokeWidth / 2f,
                    fillPaint
                )
            } else {
                for (i in 0 until path.points.size - 1) {
                    val p1 = path.points[i]
                    val p2 = path.points[i + 1]
                    canvas.drawLine(
                        p1.x * scale + offsetX,
                        p1.y * scale + offsetY,
                        p2.x * scale + offsetX,
                        p2.y * scale + offsetY,
                        paint
                    )
                }
            }
        }

        // 4. Dahili depolamaya PNG olarak kaydet
        return try {
            val drawingsDir = File(context.filesDir, "drawings")
            if (!drawingsDir.exists()) drawingsDir.mkdirs()
            val file = File(drawingsDir, "draw_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            "file://${file.absolutePath}"
        } catch (e: Exception) {
            ""
        }
    }
}


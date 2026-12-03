package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.DesignFrame
import com.example.data.model.DesignNode
import com.example.data.model.LayerType
import com.example.data.model.ShapeKind
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object ExportHelper {

    fun renderFrameToBitmap(
        context: Context,
        frame: DesignFrame,
        nodes: List<DesignNode>,
        scale: Float = 2f,
    ): Bitmap {
        val widthPx = (frame.width * scale).toInt().coerceIn(64, 2400)
        val heightPx = (frame.height * scale).toInt().coerceIn(64, 2400)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)

        // Frame background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (frame.useGradient) {
            bgPaint.shader = LinearGradient(
                0f, 0f, frame.width, frame.height,
                frame.backgroundColor.toInt(),
                frame.backgroundGradientEnd.toInt(),
                Shader.TileMode.CLAMP,
            )
        } else {
            bgPaint.color = frame.backgroundColor.toInt()
        }
        val frameRect = RectF(0f, 0f, frame.width, frame.height)
        val clipPath = Path().apply {
            addRoundRect(frameRect, frame.cornerRadius, frame.cornerRadius, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)
        canvas.drawRoundRect(frameRect, frame.cornerRadius, frame.cornerRadius, bgPaint)

        val frameNodes = nodes.filter { it.frameId == frame.id && it.visible }.sortedBy { it.zIndex }
        for (node in frameNodes) {
            drawNodeOnAndroidCanvas(context, canvas, node)
        }
        canvas.restore()
        return bitmap
    }

    private fun drawNodeOnAndroidCanvas(context: Context, canvas: Canvas, node: DesignNode) {
        canvas.save()
        val cx = node.x + node.width / 2f
        val cy = node.y + node.height / 2f
        canvas.rotate(node.rotation, cx, cy)
        val alphaInt = (node.opacity.coerceIn(0f, 1f) * 255).toInt()

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            alpha = alphaInt
            if (node.useGradient) {
                shader = LinearGradient(
                    node.x, node.y, node.x + node.width, node.y + node.height,
                    node.fillColor.toInt(),
                    node.fillGradientEnd.toInt(),
                    Shader.TileMode.CLAMP,
                )
            } else {
                color = node.fillColor.toInt()
            }
            if (node.shadowBlur > 0f) {
                setShadowLayer(node.shadowBlur, 0f, node.shadowOffsetY, node.shadowColor.toInt())
            }
        }

        val strokePaint = if (node.strokeWidth > 0f) {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = node.strokeWidth
                color = node.strokeColor.toInt()
                alpha = alphaInt
            }
        } else null

        val rect = RectF(node.x, node.y, node.x + node.width, node.y + node.height)

        when (node.type) {
            LayerType.SHAPE, LayerType.UI_COMPONENT -> {
                when (node.shapeKind) {
                    ShapeKind.CIRCLE -> {
                        val r = min(node.width, node.height) / 2f
                        canvas.drawCircle(cx, cy, r, fillPaint)
                        strokePaint?.let { canvas.drawCircle(cx, cy, r, it) }
                    }
                    ShapeKind.STAR -> {
                        val path = buildStarPath(cx, cy, min(node.width, node.height) / 2f, min(node.width, node.height) / 4.4f)
                        canvas.drawPath(path, fillPaint)
                        strokePaint?.let { canvas.drawPath(path, it) }
                    }
                    ShapeKind.HEXAGON -> {
                        val path = buildPolygonPath(cx, cy, min(node.width, node.height) / 2f, 6)
                        canvas.drawPath(path, fillPaint)
                        strokePaint?.let { canvas.drawPath(path, it) }
                    }
                    ShapeKind.TRIANGLE -> {
                        val path = Path().apply {
                            moveTo(cx, node.y)
                            lineTo(node.x + node.width, node.y + node.height)
                            lineTo(node.x, node.y + node.height)
                            close()
                        }
                        canvas.drawPath(path, fillPaint)
                        strokePaint?.let { canvas.drawPath(path, it) }
                    }
                    ShapeKind.LINE -> {
                        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = node.fillColor.toInt()
                            strokeWidth = node.strokeWidth.coerceAtLeast(4f)
                            strokeCap = Paint.Cap.ROUND
                        }
                        canvas.drawLine(node.x, cy, node.x + node.width, cy, p)
                    }
                    ShapeKind.ARROW -> {
                        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = node.fillColor.toInt()
                            strokeWidth = node.strokeWidth.coerceAtLeast(4f)
                            strokeCap = Paint.Cap.ROUND
                        }
                        canvas.drawLine(node.x, cy, node.x + node.width - 12f, cy, p)
                        canvas.drawLine(node.x + node.width - 18f, cy - 12f, node.x + node.width, cy, p)
                        canvas.drawLine(node.x + node.width - 18f, cy + 12f, node.x + node.width, cy, p)
                    }
                    else -> {
                        val radius = if (node.shapeKind == ShapeKind.PILL) node.height / 2f else node.cornerRadius
                        canvas.drawRoundRect(rect, radius, radius, fillPaint)
                        strokePaint?.let { canvas.drawRoundRect(rect, radius, radius, it) }
                    }
                }
            }

            LayerType.ICON -> {
                val radius = node.width * 0.28f
                canvas.drawRoundRect(rect, radius, radius, fillPaint)
                val badgeLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFFFFFFF.toInt()
                    textSize = node.height * 0.22f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.DEFAULT_BOLD
                }
                canvas.drawText(node.iconName.take(3).uppercase(), cx, cy + badgeLabel.textSize / 3f, badgeLabel)
            }

            LayerType.VECTOR_PATH -> {
                if (node.pathPoints.size >= 2) {
                    val path = Path()
                    node.pathPoints.forEachIndexed { idx, pt ->
                        val px = node.x + pt.x * node.width
                        val py = node.y + pt.y * node.height
                        if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    if (node.pathPoints.firstOrNull()?.isCurved == true) path.close()
                    if ((node.fillColor ushr 24) > 0) canvas.drawPath(path, fillPaint)
                    strokePaint?.let { canvas.drawPath(path, it) }
                }
            }

            LayerType.TEXT -> {
                val fontRes = when (node.fontFamily) {
                    "space_grotesk" -> R.font.space_grotesk
                    "montserrat" -> R.font.montserrat
                    "playfair" -> R.font.playfair_display
                    "jetbrains_mono" -> R.font.jetbrains_mono
                    else -> R.font.plus_jakarta_sans
                }
                val tf = try { ResourcesCompat.getFont(context, fontRes) } catch (_: Exception) { Typeface.DEFAULT }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = Typeface.create(tf, if (node.fontWeight >= 700) Typeface.BOLD else Typeface.NORMAL)
                    textSize = node.fontSize
                    color = node.fillColor.toInt()
                    alpha = alphaInt
                    if (node.shadowBlur > 0f) {
                        setShadowLayer(node.shadowBlur, 0f, node.shadowOffsetY, node.shadowColor.toInt())
                    }
                }
                val lines = node.text.split("\n")
                var lineY = node.y + node.fontSize
                for (line in lines) {
                    canvas.drawText(line, node.x, lineY, textPaint)
                    lineY += node.fontSize * 1.2f
                }
            }

            LayerType.IMAGE -> {
                canvas.drawRoundRect(rect, node.cornerRadius, node.cornerRadius, fillPaint)
            }
        }
        canvas.restore()
    }

    private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path {
        val path = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val r = if (i % 2 == 0) outerR else innerR
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    private fun buildPolygonPath(cx: Float, cy: Float, r: Float, sides: Int): Path {
        val path = Path()
        for (i in 0 until sides) {
            val angle = Math.toRadians((i * (360.0 / sides) - 90.0))
            val x = (cx + r * cos(angle)).toFloat()
            val y = (cy + r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    fun savePngToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
        val safeName = fileName.replace(Regex("[^a-zA-Z0-9_-]"), "_") + ".png"
        return try {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PixmaStudio")
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sharePng(context: Context, bitmap: Bitmap, fileName: String) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "${fileName.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Desain PNG"))
    }

    fun generateSvg(frame: DesignFrame, nodes: List<DesignNode>): String {
        val sb = StringBuilder()
        val bgHex = String.format("#%06X", (0xFFFFFF and frame.backgroundColor.toInt()))
        sb.appendLine("""<svg xmlns="http://www.w3.org/2000/svg" width="${frame.width.toInt()}" height="${frame.height.toInt()}" viewBox="0 0 ${frame.width.toInt()} ${frame.height.toInt()}">""")
        sb.appendLine("""  <rect width="100%" height="100%" rx="${frame.cornerRadius.toInt()}" fill="$bgHex" />""")
        nodes.filter { it.frameId == frame.id && it.visible }.sortedBy { it.zIndex }.forEach { n ->
            val fill = String.format("#%06X", (0xFFFFFF and n.fillColor.toInt()))
            when (n.type) {
                LayerType.TEXT -> {
                    val escaped = n.text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                    sb.appendLine("""  <text x="${n.x.toInt()}" y="${(n.y + n.fontSize).toInt()}" fill="$fill" font-size="${n.fontSize.toInt()}">${escaped}</text>""")
                }
                else -> {
                    sb.appendLine("""  <rect x="${n.x.toInt()}" y="${n.y.toInt()}" width="${n.width.toInt()}" height="${n.height.toInt()}" rx="${n.cornerRadius.toInt()}" fill="$fill" opacity="${n.opacity}" />""")
                }
            }
        }
        sb.appendLine("</svg>")
        return sb.toString()
    }

    fun shareSvg(context: Context, svgContent: String, fileName: String) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "${fileName.replace(Regex("[^a-zA-Z0-9_-]"), "_")}.svg")
        file.writeText(svgContent)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/svg+xml"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Desain SVG"))
    }

    fun generateComposeInspectCode(node: DesignNode): String {
        val hex = String.format("0x%08X", node.fillColor)
        return when (node.type) {
            LayerType.TEXT -> """
                Text(
                    text = "${node.text.replace("\n", "\\n")}",
                    fontSize = ${node.fontSize.toInt()}.sp,
                    color = Color($hex),
                    modifier = Modifier.size(${node.width.toInt()}.dp, ${node.height.toInt()}.dp)
                )
            """.trimIndent()
            else -> """
                Box(
                    modifier = Modifier
                        .size(${node.width.toInt()}.dp, ${node.height.toInt()}.dp)
                        .clip(RoundedCornerShape(${node.cornerRadius.toInt()}.dp))
                        .background(Color($hex))
                )
            """.trimIndent()
        }
    }
}

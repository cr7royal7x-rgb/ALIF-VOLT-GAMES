package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.data.PieceSetItem

@Composable
fun ChessPieceIcon(
    type: PieceType,
    color: PieceColor,
    pieceSet: PieceSetItem,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        drawChessPiece(
            type = type,
            color = color,
            pieceSet = pieceSet,
            topLeft = Offset.Zero,
            cellSize = this.size.minDimension
        )
    }
}

/**
 * Crystal-clear tournament Neo / Staunton style chess piece renderer.
 * Draws a subtle grounded drop shadow, bold silhouette fill, inner highlight
 * or rim accent, and crisp high-contrast outline so every piece is instantly
 * distinguishable on both light and dark squares.
 */
fun DrawScope.drawChessPiece(
    type: PieceType,
    color: PieceColor,
    pieceSet: PieceSetItem,
    topLeft: Offset,
    cellSize: Float
) {
    val isWhite = color == PieceColor.WHITE
    val baseFill = if (isWhite) pieceSet.whiteFill else pieceSet.blackFill
    val fillTop = if (isWhite) Color(0xFFFFFFFF) else Color(0xFF747474)
    val fillMid = baseFill
    val fillBottom = if (isWhite) Color(0xFFD6D4CE) else Color(0xFF333333)
    val stroke = if (isWhite) pieceSet.whiteStroke else pieceSet.blackStroke
    val detailStroke = if (isWhite) Color(0xFF1A1A1A) else Color(0xFF121212)
    val rimLight = if (isWhite) Color(0xFFFFFFFF) else Color(0xFF8E8E8E)
    val rightShade = if (isWhite) Color(0x2EC6C4BE) else Color(0x360E0E0E)
    val shadowColor = Color(0x2A000000)

    val s = cellSize
    val ox = topLeft.x
    val oy = topLeft.y
    val fillBrush = Brush.linearGradient(
        colors = listOf(fillTop, fillMid, fillBottom),
        start = Offset(ox + s * 0.22f, oy + s * 0.14f),
        end = Offset(ox + s * 0.80f, oy + s * 0.88f)
    )
    val outlineW = (s * 0.048f).coerceAtLeast(1.5f)
    val detailW = (s * 0.036f).coerceAtLeast(1.15f)
    val outline = Stroke(width = outlineW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val detail = Stroke(width = detailW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun px(x: Float) = ox + x * s
    fun py(y: Float) = oy + y * s

    // Draw subtle grounded contact shadow under the base
    withTransform({
        translate(left = 0f, top = s * 0.015f)
        scale(scaleX = 1.11f, scaleY = 1.11f, pivot = Offset(ox + s * 0.50f, oy + s * 0.87f))
    }) {
        drawOval(
            color = Color(0x2E000000),
            topLeft = Offset(px(0.20f), py(0.84f)),
            size = Size(s * 0.60f, s * 0.075f)
        )

        when (type) {
        PieceType.PAWN -> {
            val body = Path().apply {
                moveTo(px(0.23f), py(0.87f))
                cubicTo(px(0.23f), py(0.76f), px(0.32f), py(0.68f), px(0.38f), py(0.62f))
                lineTo(px(0.41f), py(0.47f))
                lineTo(px(0.59f), py(0.47f))
                lineTo(px(0.62f), py(0.62f))
                cubicTo(px(0.68f), py(0.68f), px(0.77f), py(0.76f), px(0.77f), py(0.87f))
                close()
            }
            val collarLeft = px(0.34f)
            val collarTop = py(0.405f)
            val collarSize = Size(s * 0.32f, s * 0.075f)
            val collarRadius = CornerRadius(s * 0.038f, s * 0.038f)
            val headCenter = Offset(px(0.50f), py(0.285f))
            val headRadius = s * 0.145f

            // Subtle drop shadow behind silhouette
            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawPath(body, color = shadowColor)
                drawRoundRect(color = shadowColor, topLeft = Offset(collarLeft, collarTop), size = collarSize, cornerRadius = collarRadius)
                drawCircle(color = shadowColor, radius = headRadius, center = headCenter)
            }

            // Fill
            drawPath(body, brush = fillBrush)
            drawRoundRect(brush = fillBrush, topLeft = Offset(collarLeft, collarTop), size = collarSize, cornerRadius = collarRadius)
            drawCircle(brush = fillBrush, radius = headRadius, center = headCenter)

            // Soft right-side shading for 3D clarity
            val shade = Path().apply {
                moveTo(px(0.56f), py(0.48f))
                lineTo(px(0.61f), py(0.63f))
                cubicTo(px(0.68f), py(0.69f), px(0.76f), py(0.77f), px(0.76f), py(0.86f))
                lineTo(px(0.61f), py(0.86f))
                cubicTo(px(0.62f), py(0.76f), px(0.57f), py(0.69f), px(0.53f), py(0.62f))
                close()
            }
            drawPath(shade, color = rightShade)

            // Specular 3D highlight sheen on left side of pawn head
            drawCircle(
                color = if (isWhite) Color.White else rimLight.copy(alpha = 0.78f),
                radius = s * 0.048f,
                center = Offset(px(0.44f), py(0.235f))
            )

            // Crisp outlines
            drawPath(body, color = stroke, style = outline)
            drawRoundRect(color = stroke, topLeft = Offset(collarLeft, collarTop), size = collarSize, cornerRadius = collarRadius, style = outline)
            drawCircle(color = stroke, radius = headRadius, center = headCenter, style = outline)

            // Crisp base rim line
            drawLine(
                color = detailStroke,
                start = Offset(px(0.29f), py(0.80f)),
                end = Offset(px(0.71f), py(0.80f)),
                strokeWidth = detailW,
                cap = StrokeCap.Round
            )
        }

        PieceType.ROOK -> {
            val rook = Path().apply {
                // Wide clean Neo battlements
                moveTo(px(0.22f), py(0.18f))
                lineTo(px(0.34f), py(0.18f))
                lineTo(px(0.34f), py(0.28f))
                lineTo(px(0.435f), py(0.28f))
                lineTo(px(0.435f), py(0.18f))
                lineTo(px(0.565f), py(0.18f))
                lineTo(px(0.565f), py(0.28f))
                lineTo(px(0.66f), py(0.28f))
                lineTo(px(0.66f), py(0.18f))
                lineTo(px(0.78f), py(0.18f))
                lineTo(px(0.78f), py(0.365f))
                lineTo(px(0.68f), py(0.435f))
                lineTo(px(0.665f), py(0.69f))
                lineTo(px(0.75f), py(0.75f))
                lineTo(px(0.79f), py(0.82f))
                lineTo(px(0.79f), py(0.87f))
                lineTo(px(0.21f), py(0.87f))
                lineTo(px(0.21f), py(0.82f))
                lineTo(px(0.25f), py(0.75f))
                lineTo(px(0.335f), py(0.69f))
                lineTo(px(0.32f), py(0.435f))
                lineTo(px(0.22f), py(0.365f))
                close()
            }

            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawPath(rook, color = shadowColor)
            }

            drawPath(rook, brush = fillBrush)

            // Right-edge subtle shadow facet
            val shade = Path().apply {
                moveTo(px(0.58f), py(0.435f))
                lineTo(px(0.68f), py(0.435f))
                lineTo(px(0.665f), py(0.69f))
                lineTo(px(0.75f), py(0.75f))
                lineTo(px(0.78f), py(0.86f))
                lineTo(px(0.61f), py(0.86f))
                lineTo(px(0.59f), py(0.69f))
                close()
            }
            drawPath(shade, color = rightShade)

            // Subtle left rim highlight
            drawLine(
                color = rimLight.copy(alpha = if (isWhite) 0.5f else 0.45f),
                start = Offset(px(0.365f), py(0.455f)),
                end = Offset(px(0.375f), py(0.675f)),
                strokeWidth = detailW,
                cap = StrokeCap.Round
            )

            // Crisp outer border
            drawPath(rook, color = stroke, style = outline)

            // Collar & base bands
            drawLine(detailStroke, Offset(px(0.25f), py(0.365f)), Offset(px(0.75f), py(0.365f)), strokeWidth = detailW, cap = StrokeCap.Round)
            drawLine(detailStroke, Offset(px(0.33f), py(0.435f)), Offset(px(0.67f), py(0.435f)), strokeWidth = detailW, cap = StrokeCap.Round)
            drawLine(detailStroke, Offset(px(0.335f), py(0.695f)), Offset(px(0.665f), py(0.695f)), strokeWidth = detailW, cap = StrokeCap.Round)
            drawLine(detailStroke, Offset(px(0.24f), py(0.785f)), Offset(px(0.76f), py(0.785f)), strokeWidth = detailW, cap = StrokeCap.Round)
        }

        PieceType.KNIGHT -> {
            // Bold classic Staunton/Neo Horse silhouette facing left
            val knight = Path().apply {
                moveTo(px(0.20f), py(0.87f))
                lineTo(px(0.81f), py(0.87f))
                lineTo(px(0.80f), py(0.77f))
                cubicTo(px(0.81f), py(0.55f), px(0.79f), py(0.30f), px(0.59f), py(0.20f))
                lineTo(px(0.51f), py(0.11f)) // ear tip
                lineTo(px(0.45f), py(0.19f))
                lineTo(px(0.39f), py(0.18f)) // forelock
                cubicTo(px(0.33f), py(0.23f), px(0.24f), py(0.35f), px(0.175f), py(0.44f))
                cubicTo(px(0.145f), py(0.49f), px(0.16f), py(0.56f), px(0.22f), py(0.585f))
                cubicTo(px(0.27f), py(0.605f), px(0.32f), py(0.57f), px(0.365f), py(0.525f))
                cubicTo(px(0.405f), py(0.485f), px(0.445f), py(0.455f), px(0.47f), py(0.465f))
                cubicTo(px(0.455f), py(0.565f), px(0.33f), py(0.645f), px(0.27f), py(0.73f))
                lineTo(px(0.21f), py(0.79f))
                close()
            }

            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawPath(knight, color = shadowColor)
            }

            drawPath(knight, brush = fillBrush)

            // Crisp mane highlight strip on back edge
            val mane = Path().apply {
                moveTo(px(0.56f), py(0.23f))
                cubicTo(px(0.70f), py(0.31f), px(0.74f), py(0.50f), px(0.73f), py(0.73f))
                lineTo(px(0.79f), py(0.77f))
                cubicTo(px(0.80f), py(0.53f), px(0.77f), py(0.31f), px(0.59f), py(0.21f))
                close()
            }
            drawPath(mane, color = rightShade)

            // Outer silhouette outline
            drawPath(knight, color = stroke, style = outline)

            // Mane interior line
            val maneLine = Path().apply {
                moveTo(px(0.54f), py(0.25f))
                cubicTo(px(0.66f), py(0.35f), px(0.69f), py(0.53f), px(0.68f), py(0.73f))
            }
            drawPath(maneLine, color = detailStroke, style = detail)

            // Eye & Nostril (crisp dark charcoal/black on both sets matching the screenshot)
            val featureColor = Color(0xFF141414)
            drawCircle(color = featureColor, radius = s * 0.030f, center = Offset(px(0.385f), py(0.315f)))
            drawCircle(color = featureColor, radius = s * 0.024f, center = Offset(px(0.235f), py(0.495f)))

            // Mouth / jawline crease
            drawLine(
                color = detailStroke,
                start = Offset(px(0.25f), py(0.54f)),
                end = Offset(px(0.34f), py(0.485f)),
                strokeWidth = detailW * 0.85f,
                cap = StrokeCap.Round
            )

            // Clean pedestal band
            drawLine(detailStroke, Offset(px(0.24f), py(0.785f)), Offset(px(0.77f), py(0.785f)), strokeWidth = detailW, cap = StrokeCap.Round)
        }

        PieceType.BISHOP -> {
            val finialCenter = Offset(px(0.50f), py(0.155f))
            val finialRadius = s * 0.062f

            val head = Path().apply {
                moveTo(px(0.50f), py(0.22f))
                cubicTo(px(0.685f), py(0.335f), px(0.70f), py(0.525f), px(0.595f), py(0.625f))
                lineTo(px(0.63f), py(0.70f))
                lineTo(px(0.37f), py(0.70f))
                lineTo(px(0.405f), py(0.625f))
                cubicTo(px(0.30f), py(0.525f), px(0.315f), py(0.335f), px(0.50f), py(0.22f))
                close()
            }

            // Classic arched Neo bishop base ribbons
            val base = Path().apply {
                moveTo(px(0.19f), py(0.86f))
                cubicTo(px(0.24f), py(0.74f), px(0.38f), py(0.72f), px(0.46f), py(0.78f))
                lineTo(px(0.50f), py(0.815f))
                lineTo(px(0.54f), py(0.78f))
                cubicTo(px(0.62f), py(0.72f), px(0.76f), py(0.74f), px(0.81f), py(0.86f))
                cubicTo(px(0.72f), py(0.88f), px(0.60f), py(0.86f), px(0.50f), py(0.835f))
                cubicTo(px(0.40f), py(0.86f), px(0.28f), py(0.88f), px(0.19f), py(0.86f))
                close()
            }

            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawCircle(color = shadowColor, radius = finialRadius, center = finialCenter)
                drawPath(head, color = shadowColor)
                drawPath(base, color = shadowColor)
            }

            drawCircle(brush = fillBrush, radius = finialRadius, center = finialCenter)
            drawPath(head, brush = fillBrush)
            drawPath(base, brush = fillBrush)

            // Right-side shading on mitre
            val shade = Path().apply {
                moveTo(px(0.54f), py(0.26f))
                cubicTo(px(0.67f), py(0.36f), px(0.68f), py(0.52f), px(0.585f), py(0.62f))
                lineTo(px(0.51f), py(0.62f))
                cubicTo(px(0.58f), py(0.52f), px(0.58f), py(0.38f), px(0.52f), py(0.27f))
                close()
            }
            drawPath(shade, color = rightShade)

            // Outlines
            drawCircle(color = stroke, radius = finialRadius, center = finialCenter, style = outline)
            drawPath(head, color = stroke, style = outline)
            drawPath(base, color = stroke, style = outline)

            // Signature crisp cross inside mitre (bold dark cross matching the screenshot)
            val crossColor = Color(0xFF141414)
            drawLine(crossColor, Offset(px(0.50f), py(0.38f)), Offset(px(0.50f), py(0.545f)), strokeWidth = detailW * 1.25f, cap = StrokeCap.Round)
            drawLine(crossColor, Offset(px(0.42f), py(0.46f)), Offset(px(0.58f), py(0.46f)), strokeWidth = detailW * 1.25f, cap = StrokeCap.Round)

            // Neck band
            drawLine(detailStroke, Offset(px(0.39f), py(0.62f)), Offset(px(0.61f), py(0.62f)), strokeWidth = detailW, cap = StrokeCap.Round)
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(px(0.24f), py(0.865f))
                lineTo(px(0.76f), py(0.865f))
                lineTo(px(0.74f), py(0.715f))
                lineTo(px(0.845f), py(0.335f)) // right spike
                lineTo(px(0.665f), py(0.525f))
                lineTo(px(0.675f), py(0.255f)) // inner right spike
                lineTo(px(0.555f), py(0.495f))
                lineTo(px(0.50f), py(0.215f))  // center spike
                lineTo(px(0.445f), py(0.495f))
                lineTo(px(0.325f), py(0.255f)) // inner left spike
                lineTo(px(0.335f), py(0.525f))
                lineTo(px(0.155f), py(0.335f)) // left spike
                lineTo(px(0.26f), py(0.715f))
                close()
            }

            val tips = listOf(
                Offset(px(0.155f), py(0.31f)),
                Offset(px(0.325f), py(0.23f)),
                Offset(px(0.50f), py(0.19f)),
                Offset(px(0.675f), py(0.23f)),
                Offset(px(0.845f), py(0.31f))
            )
            val tipR = s * 0.048f

            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawPath(crown, color = shadowColor)
                tips.forEach { drawCircle(color = shadowColor, radius = tipR, center = it) }
            }

            drawPath(crown, brush = fillBrush)
            tips.forEach { drawCircle(brush = fillBrush, radius = tipR, center = it) }

            // Right facet shading
            val shade = Path().apply {
                moveTo(px(0.60f), py(0.46f))
                lineTo(px(0.83f), py(0.34f))
                lineTo(px(0.74f), py(0.715f))
                lineTo(px(0.755f), py(0.86f))
                lineTo(px(0.60f), py(0.86f))
                close()
            }
            drawPath(shade, color = rightShade)

            // Outlines
            drawPath(crown, color = stroke, style = outline)
            tips.forEach {
                drawCircle(color = stroke, radius = tipR, center = it, style = outline)
            }

            // Crown base bands
            drawLine(detailStroke, Offset(px(0.265f), py(0.705f)), Offset(px(0.735f), py(0.705f)), strokeWidth = detailW, cap = StrokeCap.Round)
            drawLine(detailStroke, Offset(px(0.255f), py(0.785f)), Offset(px(0.745f), py(0.785f)), strokeWidth = detailW, cap = StrokeCap.Round)
        }

        PieceType.KING -> {
            // Crisp Royal Cross
            val crossVert = Path().apply {
                moveTo(px(0.50f), py(0.10f))
                lineTo(px(0.50f), py(0.305f))
            }
            val crossHoriz = Path().apply {
                moveTo(px(0.405f), py(0.185f))
                lineTo(px(0.595f), py(0.185f))
            }

            val king = Path().apply {
                moveTo(px(0.24f), py(0.865f))
                lineTo(px(0.76f), py(0.865f))
                lineTo(px(0.74f), py(0.72f))
                cubicTo(px(0.89f), py(0.55f), px(0.87f), py(0.29f), px(0.645f), py(0.305f))
                cubicTo(px(0.575f), py(0.31f), px(0.525f), py(0.34f), px(0.50f), py(0.39f))
                cubicTo(px(0.475f), py(0.34f), px(0.425f), py(0.31f), px(0.355f), py(0.305f))
                cubicTo(px(0.13f), py(0.29f), px(0.11f), py(0.55f), px(0.26f), py(0.72f))
                close()
            }

            // Crown finial dome behind cross base
            val domeCenter = Offset(px(0.50f), py(0.315f))
            val domeRadius = s * 0.068f

            withTransform({ translate(left = 0f, top = s * 0.018f) }) {
                drawPath(crossVert, color = shadowColor, style = Stroke(width = outlineW * 1.65f, cap = StrokeCap.Round))
                drawPath(crossHoriz, color = shadowColor, style = Stroke(width = outlineW * 1.65f, cap = StrokeCap.Round))
                drawCircle(color = shadowColor, radius = domeRadius, center = domeCenter)
                drawPath(king, color = shadowColor)
            }

            // Solid bold cross (crisp dark cross on both white and black sets matching screenshot)
            drawPath(crossVert, color = stroke, style = Stroke(width = outlineW * 1.65f, cap = StrokeCap.Round))
            drawPath(crossHoriz, color = stroke, style = Stroke(width = outlineW * 1.65f, cap = StrokeCap.Round))

            drawCircle(brush = fillBrush, radius = domeRadius, center = domeCenter)
            drawCircle(color = stroke, radius = domeRadius, center = domeCenter, style = outline)

            drawPath(king, brush = fillBrush)

            // Right lobe subtle shading
            val shade = Path().apply {
                moveTo(px(0.60f), py(0.32f))
                cubicTo(px(0.84f), py(0.31f), px(0.86f), py(0.55f), px(0.73f), py(0.715f))
                lineTo(px(0.75f), py(0.86f))
                lineTo(px(0.60f), py(0.86f))
                close()
            }
            drawPath(shade, color = rightShade)

            // Outer silhouette outline
            drawPath(king, color = stroke, style = outline)

            // Interior crown rib arches
            val leftRib = Path().apply {
                moveTo(px(0.50f), py(0.39f))
                lineTo(px(0.50f), py(0.695f))
            }
            drawPath(leftRib, color = detailStroke, style = detail)

            val arcCurve = Path().apply {
                moveTo(px(0.28f), py(0.635f))
                cubicTo(px(0.40f), py(0.585f), px(0.60f), py(0.585f), px(0.72f), py(0.635f))
            }
            drawPath(arcCurve, color = detailStroke, style = detail)

            // Crown base bands
            drawLine(detailStroke, Offset(px(0.265f), py(0.71f)), Offset(px(0.735f), py(0.71f)), strokeWidth = detailW, cap = StrokeCap.Round)
            drawLine(detailStroke, Offset(px(0.255f), py(0.785f)), Offset(px(0.745f), py(0.785f)), strokeWidth = detailW, cap = StrokeCap.Round)
        }
        }
    }
}

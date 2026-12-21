package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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

fun DrawScope.drawChessPiece(
    type: PieceType,
    color: PieceColor,
    pieceSet: PieceSetItem,
    topLeft: Offset,
    cellSize: Float
) {
    val fill = if (color == PieceColor.WHITE) pieceSet.whiteFill else pieceSet.blackFill
    val stroke = if (color == PieceColor.WHITE) pieceSet.whiteStroke else pieceSet.blackStroke
    val accent = pieceSet.accent
    val ox = topLeft.x
    val oy = topLeft.y
    val s = cellSize
    val strokeW = (s * 0.042f).coerceAtLeast(1.4f)
    val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    fun px(x: Float) = ox + x * s
    fun py(y: Float) = oy + y * s

    when (type) {
        PieceType.PAWN -> {
            // Pedestal base
            val base = Path().apply {
                moveTo(px(0.24f), py(0.86f))
                lineTo(px(0.76f), py(0.86f))
                lineTo(px(0.71f), py(0.72f))
                lineTo(px(0.60f), py(0.63f))
                lineTo(px(0.57f), py(0.47f))
                lineTo(px(0.43f), py(0.47f))
                lineTo(px(0.40f), py(0.63f))
                lineTo(px(0.29f), py(0.72f))
                close()
            }
            drawPath(base, color = fill)
            drawPath(base, color = stroke, style = outline)
            // Collar
            drawRoundRect(
                color = fill,
                topLeft = Offset(px(0.36f), py(0.41f)),
                size = Size(s * 0.28f, s * 0.07f),
                cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
            )
            drawRoundRect(
                color = stroke,
                topLeft = Offset(px(0.36f), py(0.41f)),
                size = Size(s * 0.28f, s * 0.07f),
                cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
                style = outline
            )
            // Head
            drawCircle(color = fill, radius = s * 0.145f, center = Offset(px(0.5f), py(0.28f)))
            drawCircle(color = stroke, radius = s * 0.145f, center = Offset(px(0.5f), py(0.28f)), style = outline)
            drawCircle(color = accent.copy(alpha = 0.35f), radius = s * 0.042f, center = Offset(px(0.45f), py(0.24f)))
        }

        PieceType.ROOK -> {
            val rook = Path().apply {
                // Battlements
                moveTo(px(0.23f), py(0.18f))
                lineTo(px(0.34f), py(0.18f))
                lineTo(px(0.34f), py(0.28f))
                lineTo(px(0.44f), py(0.28f))
                lineTo(px(0.44f), py(0.18f))
                lineTo(px(0.56f), py(0.18f))
                lineTo(px(0.56f), py(0.28f))
                lineTo(px(0.66f), py(0.28f))
                lineTo(px(0.66f), py(0.18f))
                lineTo(px(0.77f), py(0.18f))
                lineTo(px(0.77f), py(0.36f))
                lineTo(px(0.67f), py(0.43f))
                lineTo(px(0.64f), py(0.69f))
                lineTo(px(0.77f), py(0.77f))
                lineTo(px(0.77f), py(0.86f))
                lineTo(px(0.23f), py(0.86f))
                lineTo(px(0.23f), py(0.77f))
                lineTo(px(0.36f), py(0.69f))
                lineTo(px(0.33f), py(0.43f))
                lineTo(px(0.23f), py(0.36f))
                close()
            }
            drawPath(rook, color = fill)
            drawPath(rook, color = stroke, style = outline)
            drawLine(stroke, Offset(px(0.32f), py(0.41f)), Offset(px(0.68f), py(0.41f)), strokeWidth = strokeW)
            drawLine(accent.copy(alpha = 0.65f), Offset(px(0.30f), py(0.79f)), Offset(px(0.70f), py(0.79f)), strokeWidth = strokeW * 0.9f)
        }

        PieceType.KNIGHT -> {
            val knight = Path().apply {
                moveTo(px(0.22f), py(0.86f))
                lineTo(px(0.78f), py(0.86f))
                lineTo(px(0.74f), py(0.72f))
                cubicTo(px(0.75f), py(0.48f), px(0.73f), py(0.26f), px(0.55f), py(0.18f))
                lineTo(px(0.49f), py(0.13f))
                lineTo(px(0.44f), py(0.21f))
                lineTo(px(0.36f), py(0.24f))
                cubicTo(px(0.24f), py(0.36f), px(0.19f), py(0.46f), px(0.25f), py(0.53f))
                cubicTo(px(0.30f), py(0.58f), px(0.37f), py(0.51f), px(0.45f), py(0.46f))
                cubicTo(px(0.42f), py(0.57f), px(0.30f), py(0.66f), px(0.26f), py(0.74f))
                close()
            }
            drawPath(knight, color = fill)
            drawPath(knight, color = stroke, style = outline)
            // Eye & mane accent
            drawCircle(color = accent, radius = s * 0.032f, center = Offset(px(0.39f), py(0.33f)))
            drawLine(
                color = stroke,
                start = Offset(px(0.58f), py(0.26f)),
                end = Offset(px(0.65f), py(0.58f)),
                strokeWidth = strokeW * 0.85f
            )
            drawLine(accent.copy(alpha = 0.65f), Offset(px(0.29f), py(0.79f)), Offset(px(0.71f), py(0.79f)), strokeWidth = strokeW * 0.9f)
        }

        PieceType.BISHOP -> {
            // Finial ball
            drawCircle(color = fill, radius = s * 0.065f, center = Offset(px(0.5f), py(0.16f)))
            drawCircle(color = stroke, radius = s * 0.065f, center = Offset(px(0.5f), py(0.16f)), style = outline)

            val bishop = Path().apply {
                moveTo(px(0.50f), py(0.22f))
                cubicTo(px(0.68f), py(0.33f), px(0.70f), py(0.50f), px(0.58f), py(0.62f))
                lineTo(px(0.63f), py(0.70f))
                lineTo(px(0.77f), py(0.80f))
                lineTo(px(0.77f), py(0.86f))
                lineTo(px(0.23f), py(0.86f))
                lineTo(px(0.23f), py(0.80f))
                lineTo(px(0.37f), py(0.70f))
                lineTo(px(0.42f), py(0.62f))
                cubicTo(px(0.30f), py(0.50f), px(0.32f), py(0.33f), px(0.50f), py(0.22f))
                close()
            }
            drawPath(bishop, color = fill)
            drawPath(bishop, color = stroke, style = outline)
            // Mitre cut
            drawLine(stroke, Offset(px(0.46f), py(0.34f)), Offset(px(0.58f), py(0.48f)), strokeWidth = strokeW * 0.9f)
            drawLine(accent.copy(alpha = 0.7f), Offset(px(0.36f), py(0.62f)), Offset(px(0.64f), py(0.62f)), strokeWidth = strokeW * 0.9f)
        }

        PieceType.QUEEN -> {
            val queen = Path().apply {
                moveTo(px(0.25f), py(0.86f))
                lineTo(px(0.75f), py(0.86f))
                lineTo(px(0.72f), py(0.72f))
                lineTo(px(0.82f), py(0.30f))
                lineTo(px(0.63f), py(0.50f))
                lineTo(px(0.50f), py(0.22f))
                lineTo(px(0.37f), py(0.50f))
                lineTo(px(0.18f), py(0.30f))
                lineTo(px(0.28f), py(0.72f))
                close()
            }
            drawPath(queen, color = fill)
            drawPath(queen, color = stroke, style = outline)

            // Crown tips
            val tips = listOf(0.18f to 0.27f, 0.34f to 0.19f, 0.50f to 0.16f, 0.66f to 0.19f, 0.82f to 0.27f)
            for ((tx, ty) in listOf(tips[0], tips[2], tips[4])) {
                drawCircle(color = accent, radius = s * 0.05f, center = Offset(px(tx), py(ty)))
                drawCircle(color = stroke, radius = s * 0.05f, center = Offset(px(tx), py(ty)), style = outline)
            }
            drawLine(accent, Offset(px(0.31f), py(0.75f)), Offset(px(0.69f), py(0.75f)), strokeWidth = strokeW)
            drawLine(stroke, Offset(px(0.28f), py(0.69f)), Offset(px(0.72f), py(0.69f)), strokeWidth = strokeW * 0.8f)
        }

        PieceType.KING -> {
            // Royal Cross
            drawLine(stroke, Offset(px(0.50f), py(0.10f)), Offset(px(0.50f), py(0.28f)), strokeWidth = strokeW * 1.4f)
            drawLine(stroke, Offset(px(0.41f), py(0.17f)), Offset(px(0.59f), py(0.17f)), strokeWidth = strokeW * 1.4f)
            drawLine(accent, Offset(px(0.50f), py(0.11f)), Offset(px(0.50f), py(0.25f)), strokeWidth = strokeW * 0.7f)
            drawLine(accent, Offset(px(0.42f), py(0.17f)), Offset(px(0.58f), py(0.17f)), strokeWidth = strokeW * 0.7f)

            val king = Path().apply {
                moveTo(px(0.24f), py(0.86f))
                lineTo(px(0.76f), py(0.86f))
                lineTo(px(0.72f), py(0.70f))
                cubicTo(px(0.86f), py(0.54f), px(0.84f), py(0.29f), px(0.62f), py(0.31f))
                lineTo(px(0.50f), py(0.36f))
                lineTo(px(0.38f), py(0.31f))
                cubicTo(px(0.16f), py(0.29f), px(0.14f), py(0.54f), px(0.28f), py(0.70f))
                close()
            }
            drawPath(king, color = fill)
            drawPath(king, color = stroke, style = outline)
            // Center vertical rib & crown band
            drawLine(stroke, Offset(px(0.50f), py(0.36f)), Offset(px(0.50f), py(0.68f)), strokeWidth = strokeW * 0.8f)
            drawLine(accent, Offset(px(0.30f), py(0.75f)), Offset(px(0.70f), py(0.75f)), strokeWidth = strokeW)
            drawLine(stroke, Offset(px(0.28f), py(0.69f)), Offset(px(0.72f), py(0.69f)), strokeWidth = strokeW * 0.8f)
        }
    }
}

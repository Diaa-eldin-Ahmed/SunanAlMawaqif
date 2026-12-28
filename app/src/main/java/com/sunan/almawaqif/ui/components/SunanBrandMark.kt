package com.sunan.almawaqif.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SunanBrandMark(
  modifier: Modifier = Modifier,
  size: Dp = 32.dp,
) {
  val emerald = MaterialTheme.colorScheme.primary
  val gold = MaterialTheme.colorScheme.secondary
  val cream = MaterialTheme.colorScheme.surface

  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h / 2f

    // Soft emerald circular medallion
    drawCircle(
      color = emerald,
      radius = w * 0.48f,
    )

    // 8-point Rub el Hizb star in gold
    val sqSize = w * 0.56f
    val topLeft = Offset(cx - sqSize / 2f, cy - sqSize / 2f)
    val strokeWidth = w * 0.055f

    drawRect(
      color = gold,
      topLeft = topLeft,
      size = Size(sqSize, sqSize),
      style = Stroke(width = strokeWidth),
    )
    rotate(degrees = 45f, pivot = Offset(cx, cy)) {
      drawRect(
        color = gold,
        topLeft = topLeft,
        size = Size(sqSize, sqSize),
        style = Stroke(width = strokeWidth),
      )
    }

    // Inner cream circle
    drawCircle(
      color = cream,
      radius = w * 0.24f,
    )

    // Open book / Sunnah glyph inside
    val bookPath = Path().apply {
      moveTo(cx - w * 0.13f, cy - h * 0.04f)
      cubicTo(
        cx - w * 0.06f, cy - h * 0.07f,
        cx - w * 0.02f, cy - h * 0.06f,
        cx, cy - h * 0.02f,
      )
      cubicTo(
        cx + w * 0.02f, cy - h * 0.06f,
        cx + w * 0.06f, cy - h * 0.07f,
        cx + w * 0.13f, cy - h * 0.04f,
      )
      lineTo(cx + w * 0.13f, cy + h * 0.09f)
      cubicTo(
        cx + w * 0.06f, cy + h * 0.06f,
        cx + w * 0.02f, cy + h * 0.07f,
        cx, cy + h * 0.10f,
      )
      cubicTo(
        cx - w * 0.02f, cy + h * 0.07f,
        cx - w * 0.06f, cy + h * 0.06f,
        cx - w * 0.13f, cy + h * 0.09f,
      )
      close()
    }
    drawPath(path = bookPath, color = emerald)
  }
}

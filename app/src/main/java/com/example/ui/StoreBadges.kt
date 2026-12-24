package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modern emerald-teal faceted seal with a crisp rounded checkmark,
 * replacing the dated flat Material Verified glyph.
 */
@Composable
fun ZayaanVerifiedSeal(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    badgeDescription: String? = "Verified"
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val topColor = if (isDark) Color(0xFF28E7AE) else Color(0xFF0EC78E)
    val midColor = if (isDark) Color(0xFF00B684) else Color(0xFF00966B)
    val bottomColor = if (isDark) Color(0xFF007D5C) else Color(0xFF006C4A)
    val rimColor = if (isDark) Color(0xFF9DFCE0) else Color(0xFFFFFFFF)

    val semanticModifier = if (badgeDescription != null) {
        modifier.semantics { contentDescription = badgeDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticModifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = minOf(w, h) * 0.48f
        val innerR = outerR * 0.84f

        // Smooth 8-lobed rosette using quadratic curves between alternating peaks and valleys
        val points = 16
        val sealPath = Path()
        val vertices = ArrayList<Offset>(points)
        for (i in 0 until points) {
            val angle = (-PI / 2.0) + (i * (2.0 * PI / points))
            val r = if (i % 2 == 0) outerR else innerR
            vertices.add(
                Offset(
                    x = cx + (cos(angle) * r).toFloat(),
                    y = cy + (sin(angle) * r).toFloat()
                )
            )
        }
        val firstMidX = (vertices.last().x + vertices.first().x) / 2f
        val firstMidY = (vertices.last().y + vertices.first().y) / 2f
        sealPath.moveTo(firstMidX, firstMidY)
        for (i in vertices.indices) {
            val curr = vertices[i]
            val next = vertices[(i + 1) % vertices.size]
            val midX = (curr.x + next.x) / 2f
            val midY = (curr.y + next.y) / 2f
            sealPath.quadraticTo(curr.x, curr.y, midX, midY)
        }
        sealPath.close()

        // Main emerald-to-teal metallic gradient fill
        drawPath(
            path = sealPath,
            brush = Brush.linearGradient(
                colors = listOf(topColor, midColor, bottomColor),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Subtle luminous specular sheen along top-left rim
        drawPath(
            path = sealPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    rimColor.copy(alpha = 0.45f),
                    Color.Transparent
                ),
                start = Offset(0f, 0f),
                end = Offset(w * 0.72f, h * 0.72f)
            ),
            style = Stroke(width = minOf(w, h) * 0.06f)
        )

        // Crisp geometric checkmark with rounded stroke caps
        val tickPath = Path().apply {
            moveTo(w * 0.30f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.66f)
            lineTo(w * 0.71f, h * 0.37f)
        }
        drawPath(
            path = tickPath,
            color = Color.White,
            style = Stroke(
                width = minOf(w, h) * 0.135f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Clean translucent emerald badge with a smooth rounded checkmark,
 * replacing heavy flat CheckCircle icons inside status pills.
 */
@Composable
fun InstalledCheckBadge(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    badgeDescription: String? = "Installed"
) {
    val semanticModifier = if (badgeDescription != null) {
        modifier.semantics { contentDescription = badgeDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticModifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = minOf(w, h) * 0.46f

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.24f),
                    accentColor.copy(alpha = 0.12f)
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            ),
            radius = radius
        )

        drawCircle(
            color = accentColor.copy(alpha = 0.55f),
            radius = radius,
            style = Stroke(width = minOf(w, h) * 0.08f)
        )

        val tickPath = Path().apply {
            moveTo(w * 0.31f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.65f)
            lineTo(w * 0.70f, h * 0.38f)
        }
        drawPath(
            path = tickPath,
            color = accentColor,
            style = Stroke(
                width = minOf(w, h) * 0.13f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

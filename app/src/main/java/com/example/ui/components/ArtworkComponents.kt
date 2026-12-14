package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArtworkMotif
import com.example.data.model.ArtworkTheme
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.ElectricPink
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.VoidPurple
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SurMusicBrandWordmark(
  fontSize: TextUnit = 22.sp,
  italic: Boolean = true,
) {
  val text = buildAnnotatedString {
    withStyle(
      SpanStyle(
        color = Color.White,
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = fontSize,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
      ),
    ) {
      append("Sur")
    }
    withStyle(
      SpanStyle(
        brush = Brush.linearGradient(listOf(NeonPurple, VividMagenta, NeonCyan)),
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = fontSize,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
      ),
    ) {
      append("Music")
    }
  }
  Text(text = text)
}

@Composable
fun SurMusicHeadphoneEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 112.dp,
) {
  val infinite = rememberInfiniteTransition(label = "emblem_glow")
  val pulse by infinite.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse",
  )

  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h * 0.48f

    // Radial neon aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          NeonPurple.copy(alpha = 0.35f * pulse),
          NeonCyan.copy(alpha = 0.14f * pulse),
          Color.Transparent,
        ),
        center = Offset(cx, cy),
        radius = w * 0.52f,
      ),
      radius = w * 0.52f,
      center = Offset(cx, cy),
    )

    val neonBrush = Brush.linearGradient(
      colors = listOf(NeonCyan, NeonPurple, VividMagenta),
      start = Offset(w * 0.15f, h * 0.12f),
      end = Offset(w * 0.85f, h * 0.78f),
    )

    // Headphone arch
    val archSize = Size(w * 0.66f, h * 0.62f)
    val archTopLeft = Offset(cx - archSize.width / 2f, h * 0.14f)
    drawArc(
      brush = neonBrush,
      startAngle = 185f,
      sweepAngle = 170f,
      useCenter = false,
      topLeft = archTopLeft,
      size = archSize,
      style = Stroke(width = w * 0.085f, cap = StrokeCap.Round),
    )

    // Left earcup
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(NeonCyan, NeonPurple)),
      topLeft = Offset(w * 0.11f, h * 0.42f),
      size = Size(w * 0.14f, h * 0.25f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )
    // Right earcup
    drawRoundRect(
      brush = Brush.verticalGradient(listOf(NeonPurple, ElectricPink)),
      topLeft = Offset(w * 0.75f, h * 0.42f),
      size = Size(w * 0.14f, h * 0.25f),
      cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
    )

    // Center play triangle
    val playPath = Path().apply {
      moveTo(cx - w * 0.09f, cy - h * 0.13f)
      lineTo(cx + w * 0.15f, cy)
      lineTo(cx - w * 0.09f, cy + h * 0.13f)
      close()
    }
    drawPath(
      path = playPath,
      brush = Brush.linearGradient(listOf(Color.White, Color(0xFFE9D5FF))),
    )

    // Equalizer dots/bars below play triangle
    val barHeights = listOf(0.06f, 0.10f, 0.14f, 0.10f, 0.06f)
    val barSpacing = w * 0.065f
    val startX = cx - barSpacing * 2f
    val baseY = h * 0.80f
    barHeights.forEachIndexed { idx, ratio ->
      val bh = h * ratio
      val bx = startX + idx * barSpacing
      drawRoundRect(
        brush = neonBrush,
        topLeft = Offset(bx - w * 0.018f, baseY - bh / 2f),
        size = Size(w * 0.036f, bh),
        cornerRadius = CornerRadius(w * 0.018f, w * 0.018f),
      )
    }
  }
}

@Composable
fun SongDynamicBackground(
  artworkTheme: ArtworkTheme,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  val primary by animateColorAsState(
    targetValue = Color(artworkTheme.primaryHex),
    animationSpec = tween(700),
    label = "bg_primary",
  )
  val secondary by animateColorAsState(
    targetValue = Color(artworkTheme.secondaryHex),
    animationSpec = tween(700),
    label = "bg_secondary",
  )
  val accent by animateColorAsState(
    targetValue = Color(artworkTheme.accentHex),
    animationSpec = tween(700),
    label = "bg_accent",
  )

  val infinite = rememberInfiniteTransition(label = "bg_motion")
  val phase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = if (isPlaying) 6000 else 12000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "phase",
  )

  Canvas(
    modifier = modifier
      .fillMaxSize()
      .background(VoidPurple),
  ) {
    val w = size.width
    val h = size.height

    // Base deep vertical atmospheric gradient
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(
          primary.copy(alpha = 0.82f),
          DeepNightSurface,
          VoidPurple,
        ),
      ),
    )

    // Upper-left neon orb
    val driftX = sin(phase * 2f * PI.toFloat()) * w * 0.06f
    val driftY = sin(phase * 2f * PI.toFloat() + 1.2f) * h * 0.03f
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(secondary.copy(alpha = 0.45f), Color.Transparent),
        center = Offset(w * 0.25f + driftX, h * 0.22f + driftY),
        radius = w * 0.72f,
      ),
      radius = w * 0.72f,
      center = Offset(w * 0.25f + driftX, h * 0.22f + driftY),
    )

    // Mid-right cyan/accent aura
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent),
        center = Offset(w * 0.82f - driftX, h * 0.48f - driftY),
        radius = w * 0.65f,
      ),
      radius = w * 0.65f,
      center = Offset(w * 0.82f - driftX, h * 0.48f - driftY),
    )

    // Motif-specific background scene elements
    when (artworkTheme.motif) {
      ArtworkMotif.NEON_RAIN -> {
        for (i in 0..16) {
          val x = (w / 16f) * i + (phase * 40f) % 40f
          val yStart = ((i * 137f + phase * h) % h)
          drawLine(
            color = accent.copy(alpha = 0.18f),
            start = Offset(x, yStart),
            end = Offset(x - 14f, yStart + 65f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round,
          )
        }
      }

      ArtworkMotif.MOON_WAVES, ArtworkMotif.HORIZON_GLOW -> {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.18f), accent.copy(alpha = 0.08f), Color.Transparent),
            center = Offset(w * 0.76f, h * 0.16f),
            radius = w * 0.28f,
          ),
          radius = w * 0.28f,
          center = Offset(w * 0.76f, h * 0.16f),
        )
      }

      else -> {
        // Flowing aurora wave ribbons
        val wavePath = Path().apply {
          moveTo(0f, h * 0.64f)
          for (step in 0..20) {
            val px = (w / 20f) * step
            val py = h * 0.64f + sin(step * 0.45f + phase * 2f * PI.toFloat()) * h * 0.045f
            lineTo(px, py)
          }
        }
        drawPath(
          path = wavePath,
          brush = Brush.horizontalGradient(listOf(accent.copy(alpha = 0.25f), secondary.copy(alpha = 0.28f))),
          style = Stroke(width = 5f, cap = StrokeCap.Round),
        )
      }
    }

    // Subtle dark readability scrim at bottom
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(Color.Transparent, VoidPurple.copy(alpha = 0.75f), VoidPurple),
        startY = h * 0.45f,
        endY = h,
      ),
    )
  }
}

@Composable
fun SongArtworkCard(
  artworkTheme: ArtworkTheme,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 18.dp,
  showCenterIcon: Boolean = true,
) {
  val primary = Color(artworkTheme.primaryHex)
  val secondary = Color(artworkTheme.secondaryHex)
  val accent = Color(artworkTheme.accentHex)

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .background(
        Brush.linearGradient(
          colors = listOf(primary, secondary.copy(alpha = 0.85f), accent.copy(alpha = 0.6f)),
        ),
      )
      .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(cornerRadius)),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Glowing horizon / orb
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(accent.copy(alpha = 0.6f), secondary.copy(alpha = 0.25f), Color.Transparent),
          center = Offset(w * 0.68f, h * 0.30f),
          radius = w * 0.55f,
        ),
        radius = w * 0.55f,
        center = Offset(w * 0.68f, h * 0.30f),
      )

      // Stylized sound wave / horizon hill silhouette
      val hill = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.72f)
        quadraticTo(w * 0.32f, h * 0.56f, w * 0.62f, h * 0.74f)
        quadraticTo(w * 0.84f, h * 0.86f, w, h * 0.66f)
        lineTo(w, h)
        close()
      }
      drawPath(
        path = hill,
        color = VoidPurple.copy(alpha = 0.55f),
      )
    }

    if (showCenterIcon) {
      val icon = when (artworkTheme.motif) {
        ArtworkMotif.CROWN_STAGE -> Icons.Rounded.WorkspacePremium
        ArtworkMotif.PALM_TWILIGHT -> Icons.Rounded.WbSunny
        ArtworkMotif.MOON_WAVES -> Icons.Rounded.NightsStay
        ArtworkMotif.HEADPHONES_SUNSET, ArtworkMotif.COSMIC_HEADPHONES -> Icons.Rounded.Headphones
        ArtworkMotif.TIKTOK_NEON -> Icons.Rounded.GraphicEq
        else -> Icons.Rounded.MusicNote
      }
      val iconTint = if (artworkTheme.motif == ArtworkMotif.CROWN_STAGE) NeonGold else Color.White.copy(alpha = 0.92f)
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(VoidPurple.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(26.dp),
        )
      }
    }
  }
}

@Composable
fun NeonEqualizerWaveform(
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
  barCount: Int = 34,
  barColorStart: Color = NeonCyan,
  barColorMid: Color = NeonPurple,
  barColorEnd: Color = ElectricPink,
) {
  val infinite = rememberInfiniteTransition(label = "eq")
  val animTime by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "eq_time",
  )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val step = w / barCount.toFloat()
    val barWidth = (step * 0.48f).coerceAtLeast(3f)

    for (i in 0 until barCount) {
      val norm = i.toFloat() / (barCount - 1).coerceAtLeast(1)
      val envelope = sin(norm * PI).toFloat().coerceIn(0.25f, 1f)
      val dynamic = if (isPlaying) {
        0.35f + 0.65f * kotlin.math.abs(sin(animTime + i * 0.55f))
      } else {
        0.22f + 0.38f * kotlin.math.abs(sin(i * 0.65f))
      }
      val barH = (h * envelope * dynamic).coerceAtLeast(6f)
      val x = i * step + (step - barWidth) / 2f
      val y = (h - barH) / 2f

      val color = when {
        norm < 0.5f -> lerpColor(barColorStart, barColorMid, norm * 2f)
        else -> lerpColor(barColorMid, barColorEnd, (norm - 0.5f) * 2f)
      }
      drawRoundRect(
        color = color,
        topLeft = Offset(x, y),
        size = Size(barWidth, barH),
        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
      )
    }
  }
}

private fun lerpColor(start: Color, stop: Color, fraction: Float): Color {
  val f = fraction.coerceIn(0f, 1f)
  return Color(
    red = start.red + (stop.red - start.red) * f,
    green = start.green + (stop.green - start.green) * f,
    blue = start.blue + (stop.blue - start.blue) * f,
    alpha = start.alpha + (stop.alpha - start.alpha) * f,
  )
}

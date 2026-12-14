package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.NeonEqualizerWaveform
import com.example.ui.components.SurMusicBrandWordmark
import com.example.ui.components.SurMusicHeadphoneEmblem
import com.example.ui.theme.DeepNightSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.VividMagenta
import com.example.ui.theme.VoidPurple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashComplete: () -> Unit,
) {
  LaunchedEffect(Unit) {
    delay(1450L)
    onSplashComplete()
  }

  val infinite = rememberInfiniteTransition(label = "splash_ring")
  val rotation by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(1100, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "ring_rot",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF150833), DeepNightSurface, VoidPurple),
        ),
      )
      .systemBarsPadding(),
    contentAlignment = Alignment.Center,
  ) {
    // Ambient radial glow behind logo
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(NeonPurple.copy(alpha = 0.28f), Color.Transparent),
          center = Offset(size.width * 0.5f, size.height * 0.36f),
          radius = size.width * 0.65f,
        ),
        radius = size.width * 0.65f,
        center = Offset(size.width * 0.5f, size.height * 0.36f),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(NeonCyan.copy(alpha = 0.16f), Color.Transparent),
          center = Offset(size.width * 0.35f, size.height * 0.62f),
          radius = size.width * 0.5f,
        ),
        radius = size.width * 0.5f,
        center = Offset(size.width * 0.35f, size.height * 0.62f),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 32.dp),
    ) {
      SurMusicHeadphoneEmblem(size = 136.dp)
      Spacer(modifier = Modifier.height(14.dp))
      SurMusicBrandWordmark(fontSize = 40.sp, italic = true)
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.tagline),
        color = SoftLavender,
        fontSize = 15.sp,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Medium,
      )
      Spacer(modifier = Modifier.height(34.dp))
      NeonEqualizerWaveform(
        isPlaying = true,
        modifier = Modifier
          .fillMaxWidth(0.75f)
          .height(60.dp),
        barCount = 28,
      )
      Spacer(modifier = Modifier.height(32.dp))
      Canvas(modifier = Modifier.size(44.dp)) {
        drawCircle(
          color = Color.White.copy(alpha = 0.12f),
          style = Stroke(width = 4.dp.toPx()),
        )
        rotate(rotation) {
          drawArc(
            brush = Brush.sweepGradient(listOf(NeonCyan, NeonPurple, VividMagenta, Color.Transparent)),
            startAngle = 0f,
            sweepAngle = 250f,
            useCenter = false,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.loading),
        color = SoftLavender.copy(alpha = 0.85f),
        fontSize = 13.sp,
      )
    }
  }
}

package com.example.medireach

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import com.example.medireach.ui.theme.*
import android.animation.ValueAnimator
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign

@Composable
fun Welcome(google: () -> Unit, go: Go) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(240, easing = PressEase)) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Mint).safeDrawingPadding()) {
        val art = minOf(maxWidth * .91f, (maxHeight * .485f).coerceAtLeast(255.dp), 490.dp)
        val heading = (maxWidth.value * .115f).toInt().coerceIn(34, 52)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
            .graphicsLayer {
                alpha = entrance.value
                translationY = (1 - entrance.value) * Space.section.toPx()
            }.padding(vertical = Space.compact), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly) {
            Column(Modifier.padding(horizontal = Space.regular), horizontalAlignment = Alignment.CenterHorizontally) {
                Editorial("Welcome to", "MediReach", heading, true)
                Spacer(Modifier.height(Space.compact))
                Text("Order medicines for home delivery.", color = Ink.copy(.76f),
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
            Capsule(art)
            Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(horizontal = Space.large),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Action("Sign in with Google", Modifier.fillMaxWidth(), Mark.Google) { google() }
                Spacer(Modifier.height(Space.compact))
                Action("Sign in with phone", Modifier.fillMaxWidth(), Mark.Phone, secondary = true) {
                    go("login")
                }
                Spacer(Modifier.height(Space.small))
                Row(Modifier.press { go("register") }.heightIn(min = Metrics.touch),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("New to MediReach?  ", color = Muted, style = MaterialTheme.typography.bodyMedium)
                    Text("Sign up", color = DeepTeal, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun Capsule(size: Dp) {
    val floating = if (ValueAnimator.areAnimatorsEnabled()) {
        rememberInfiniteTransition(label = "Capsule").animateFloat(-4f, 4f,
            infiniteRepeatable(tween(3100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Float")
    } else null
    val edge = CapsuleBackdrop
    Box(Modifier.fillMaxWidth().height(size).graphicsLayer {
        translationY = (floating?.value ?: 0f).dp.toPx()
    }.background(edge), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size)) {
            AsyncImage(R.drawable.capsule, "An open capsule scattering turquoise beads", Modifier.fillMaxSize())
            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                0f to edge, .016f to edge.copy(0f), .984f to edge.copy(0f), 1f to edge
            )))
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to Mint, .05f to Mint.copy(0f), .8f to Mint.copy(0f), 1f to Mint
        )))
    }
}

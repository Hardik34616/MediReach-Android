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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform

val PressEase = CubicBezierEasing(.23f, 1f, .32f, 1f)

enum class Mark(val path: String) {
    Star("M12 2 L15 8.5 L22 9 L16.8 14 L18.3 21 L12 17.5 L5.7 21 L7.2 14 L2 9 L9 8.5 Z"),
    Home("M3 10 Q3 8.7 4 8 L10 3 Q12 1.5 14 3 L20 8 Q21 8.7 21 10 V19 Q21 22 18 22 H6 Q3 22 3 19 Z M10 18 H14"),
    Medicine("M3 13 L13 3 A5.7 5.7 0 0 1 21 11 L11 21 A5.7 5.7 0 0 1 3 13 Z M8 8 L16 16"),
    Orders("M8 5 H6 Q3 5 3 8 V19 Q3 22 6 22 H18 Q21 22 21 19 V8 Q21 5 18 5 H16 M8 5 Q8 2 10 2 H14 Q16 2 16 5 V7 H8 Z M8 12 H16 M8 16 H13"),
    Profile("M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 M3 20 C3 12 21 12 21 20 Q21 22 12 22 Q3 22 3 20"),
    Bell("M5 10 C5 0 19 0 19 10 Q19 14 21 16 Q22 19 12 19 Q2 19 3 16 Q5 14 5 10 M10 22 Q12 23 14 22"),
    Pin("M12 22 Q4 15 4 10 A8 8 0 1 1 20 10 Q20 15 12 22 Z M15 10 A3 3 0 1 1 9 10 A3 3 0 1 1 15 10"),
    Search("M18 10 A8 8 0 1 1 2 10 A8 8 0 1 1 18 10 M16 16 L22 22"),
    Filter("M2 7 H5 M11 7 H22 M2 17 H13 M19 17 H22 M11 7 A3 3 0 1 1 5 7 A3 3 0 1 1 11 7 M19 17 A3 3 0 1 1 13 17 A3 3 0 1 1 19 17"),
    Arrow("M5 19 L19 5 M7 5 H19 V17"),
    Back("M15 4 L7 12 L15 20"), Next("M9 5 L16 12 L9 19"),
    Plus("M4 12 H20 M12 4 V20"), Minus("M4 12 H20"), Close("M5 5 L19 19 M5 19 L19 5"),
    Bag("M4 8 H20 L21 19 Q21 22 18 22 H6 Q3 22 3 19 Z M8 10 V6 A4 4 0 1 1 16 6 V10"),
    Upload("M12 16 V3 M6 9 L12 3 L18 9 M3 15 V18 Q3 21 6 21 H18 Q21 21 21 18 V15"),
    Phone("M4 3 L7 2 Q8 2 9 5 L10 8 L8 10 Q10 14 14 16 L16 14 L21 16 Q23 17 21 20 Q20 23 15 21 Q5 17 2.5 7 Q2 4 4 3 Z"),
    Check("M3 12 L9 18 L21 5"),
    Google("M21.6 12.2 Q21.6 10.9 21.4 10 H12 V14 H17.5 C16 20 6 19.5 6 12 C6 6 12 4 16 7.5 L19 4.5 C13 -1 2 2 2 12 C2 25 21.6 25.5 21.6 12.2")
}

@Composable
fun Glyph(mark: Mark, color: Color = Ink, size: Dp = Metrics.icon) {
    val path = remember(mark) { PathParser().parsePathString(mark.path).toPath() }
    Canvas(Modifier.size(size)) {
        scale(this.size.width / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            if (mark == Mark.Google || mark == Mark.Star) drawPath(path, color)
            else drawPath(path, color, style = Stroke(1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

fun Modifier.press(enabled: Boolean = true, action: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    val zoom = animateFloatAsState(if (down) .97f else 1f, tween(120, easing = PressEase), label = "Press")
    graphicsLayer { scaleX = zoom.value; scaleY = zoom.value }
        .clickable(source, null, enabled, role = Role.Button, onClick = action)
}

@Composable
fun RoundButton(mark: Mark, label: String, bg: Color = Paper, tint: Color = Ink,
                enabled: Boolean = true, action: () -> Unit) {
    Box(Modifier.size(Metrics.touch).semantics { contentDescription = label }.press(enabled, action)
        .background(bg, CircleShape).border(1.dp, Paper.copy(.24f), CircleShape), Alignment.Center) {
        Glyph(mark, if (enabled) tint else tint.copy(.3f))
    }
}

@Composable
fun Action(text: String, modifier: Modifier = Modifier, icon: Mark? = null,
           secondary: Boolean = false, enabled: Boolean = true, action: () -> Unit) {
    val color = if (!enabled) Paper else if (secondary) DeepTeal else Ink
    Row(modifier.heightIn(min = Metrics.action).press(enabled, action)
        .background(if (!enabled) Muted else if (secondary) Paper else Turquoise, CircleShape)
        .padding(horizontal = Space.regular, vertical = Space.compact),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        icon?.let { Glyph(it, color); Spacer(Modifier.width(Space.compact)) }
        Text(text, color = color, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
fun Editorial(first: String, second: String, size: Int, centered: Boolean = false) {
    Column(horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
        val style = LocalTextStyle.current.copy(
            textGeometricTransform = TextGeometricTransform(skewX = -.17f),
            letterSpacing = (-.04).em, fontSize = size.sp, lineHeight = (size * 1.18).sp,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        Text(first, style = style, color = if (centered) DeepTeal else Muted,
            fontWeight = FontWeight.Medium)
        Text(second, style = style, color = if (centered) Teal else Ink,
            fontWeight = FontWeight.ExtraBold)
    }
}

val LocalTicks = compositionLocalOf { true }

@Composable
fun Quantity(count: Int, change: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val ticks = LocalTicks.current
    fun step(value: Int) {
        change(value)
        if (ticks) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }
    Row(Modifier.background(Paper.copy(.5f), CircleShape), verticalAlignment = Alignment.CenterVertically) {
        RoundButton(Mark.Minus, "Decrease quantity", Paper.copy(.75f), enabled = count > 1) { step(count - 1) }
        Text(count.toString(), Modifier.widthIn(min = Space.large).semantics { liveRegion = LiveRegionMode.Polite },
            textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        RoundButton(Mark.Plus, "Increase quantity", Paper.copy(.75f), enabled = count < 99) { step(count + 1) }
    }
}

@Composable
fun Avatar(index: Int) {
    AsyncImage(portraits[index], null, Modifier.size(Metrics.avatar).clip(CircleShape), contentScale = ContentScale.Crop)
}

@Composable
fun Choice(text: String, active: Boolean, modifier: Modifier = Modifier,
           fill: Color = Turquoise, onFill: Color = Ink, idle: Color = Paper, action: () -> Unit) {
    val background by animateColorAsState(if (active) fill else idle, tween(160, easing = PressEase), label = "Selection")
    val foreground by animateColorAsState(if (active) onFill else Ink.copy(.78f), tween(160, easing = PressEase), label = "Label")
    Box(modifier.semantics { selected = active }.press(action = action)
        .heightIn(min = Metrics.touch).background(background, CircleShape).padding(5.dp), Alignment.Center) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = foreground, textAlign = TextAlign.Center)
    }
}

@Composable
fun SlidingTabs(index: Int, count: Int, tint: Color, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    // Two spring speeds stretch the leading edge, then let the trailing edge catch up.
    val lead = animateFloatAsState(index.toFloat(), spring(.75f, 475f), label = "Pill leading edge")
    val tail = animateFloatAsState(index.toFloat(), spring(.85f, 305f), label = "Pill trailing edge")
    Row(modifier.selectableGroup().drawBehind {
        val cell = size.width / count
        val center = (lead.value + tail.value) / 2 + .5f
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - center * cell else center * cell
        val stretch = kotlin.math.abs(lead.value - tail.value).coerceAtMost(.35f)
        val width = cell * (1 + stretch)
        val height = size.height * (1 - stretch * .22f)
        val origin = Offset(x - width / 2, (size.height - height) / 2)
        val bounds = Size(width, height)
        val radius = CornerRadius(height / 2)
        drawRoundRect(Ink.copy(.08f), origin + Offset(0f, 1.dp.toPx()), bounds, radius)
        drawRoundRect(tint, origin, bounds, radius)
    }, verticalAlignment = Alignment.CenterVertically, content = content)
}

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
import androidx.compose.ui.semantics.*
import androidx.compose.foundation.selection.*
import androidx.compose.ui.text.style.TextAlign

@Composable
fun Details(item: Medicine, inCart: Int?, back: () -> Unit, cart: () -> Unit, add: (Int) -> Unit, photo: Photo) {
    var quantity by rememberSaveable(item.id, inCart) { mutableIntStateOf(inCart ?: 1) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val glass = Paper.copy(.22f)
    BoxWithConstraints(Modifier.fillMaxSize().background(Mint)) {
        val hero = minOf(maxWidth * 1.25f, maxHeight * .57f).coerceAtLeast(300.dp)
        val side = maxOf(Space.gutter, (maxWidth - 600.dp) / 2)
        val wide = maxWidth > 560.dp && maxHeight < maxWidth * 1.25f
        val scroll = rememberScrollState()
        val info: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .background(Brush.verticalGradient(
                    0f to Mint.copy(.94f), .1f to Mint, 1f to Mint
                )).padding(horizontal = if (wide) Space.gutter else side, vertical = Space.section),
                verticalArrangement = Arrangement.spacedBy(Space.regular)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(end = Space.small)) {
                        Text(item.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${item.category}  ·  ₹${item.price}", color = DeepTeal, style = MaterialTheme.typography.labelLarge)
                    }
                    Quantity(quantity) { quantity = it }
                }
                Row(Modifier.fillMaxWidth().background(Paper.copy(.45f), CircleShape)
                    .border(1.dp, Paper.copy(.7f), CircleShape).padding(Space.tiny)
                    .selectableGroup()) {
                    listOf("Description", "Reviews", "Usage info").forEachIndexed { index, label ->
                        val active = tab == index
                        val fill by animateColorAsState(if (active) Paper else Color.Transparent,
                            tween(160), label = "Segment tint")
                        Box(Modifier.weight(if (index == 0) 1.15f else 1f).heightIn(min = Metrics.touch)
                            .clip(CircleShape).background(fill)
                            .selectable(active, role = Role.Tab) { tab = index }, Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelMedium,
                                color = if (active) DeepTeal else Muted, textAlign = TextAlign.Center)
                        }
                    }
                }
                Text(when (tab) {
                    0 -> item.description
                    1 -> "No reviews yet for ${item.name}."
                    else -> "This demo pack has no usage instructions. Ask your pharmacist about your own prescription."
                }, Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyLarge)
                Text(if (item.prescription) "Prescription required  ·  Demo product" else "Demo product  ·  ${item.pack}",
                    color = DeepTeal, style = MaterialTheme.typography.labelMedium)
            }
        }
        val purchase: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = if (wide) Space.regular else side, vertical = Space.compact),
                horizontalArrangement = Arrangement.spacedBy(Space.compact), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Total cost", style = MaterialTheme.typography.bodyMedium)
                    Text("₹${item.price * quantity}", Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.headlineSmall)
                }
                Action(when {
                    !item.available -> "Sold out"
                    inCart != null -> "Update cart"
                    else -> "Add to cart"
                }, Modifier.weight(1.6f), enabled = item.available) { add(quantity) }
            }
        }
        val image: @Composable (Modifier) -> Unit = { modifier ->
            Box(modifier.background(DeepTeal)) {
                photo(item, Modifier.matchParentSize())
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Space.regular, vertical = Space.compact),
                    verticalAlignment = Alignment.CenterVertically) {
                    RoundButton(Mark.Back, "Back", glass, Paper, action = back)
                    Text("Details", Modifier.weight(1f), textAlign = TextAlign.Center, color = Paper,
                        style = MaterialTheme.typography.titleMedium)
                    RoundButton(Mark.Bag, "Cart", glass, Paper, action = cart)
                }
            }
        }
        if (wide) {
            Row(Modifier.fillMaxSize().displayCutoutPadding()) {
                image(Modifier.weight(.9f).fillMaxHeight())
                Column(Modifier.weight(1f).statusBarsPadding()) {
                    Box(Modifier.weight(1f).verticalScroll(scroll)) { info() }
                    purchase()
                }
            }
        } else {
            Column {
                Box(Modifier.weight(1f).verticalScroll(scroll)) {
                    image(Modifier.fillMaxWidth().height(hero))
                    Box(Modifier.padding(top = hero - 36.dp)) { info() }
                }
                purchase()
            }
        }
    }
}

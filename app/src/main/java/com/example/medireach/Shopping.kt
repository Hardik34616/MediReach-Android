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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign

@Composable
fun CartButton(count: Int, cart: () -> Unit) {
    Box {
        RoundButton(Mark.Bag, "Cart", action = cart)
        if (count > 0) Text(count.toString(), Modifier.align(Alignment.TopEnd)
            .background(DeepTeal, CircleShape).padding(horizontal = 5.dp), color = Paper,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun DemoNote(modifier: Modifier = Modifier) {
    Text("Demo catalogue · Sample products and prices", modifier.fillMaxWidth(),
        color = Muted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
}

@Composable
fun Prescription(state: PharmacyState, modifier: Modifier = Modifier, compact: Boolean = false, go: Go) {
    val ready = state.attachment != null
    Row(modifier.fillMaxWidth().background(Paper.copy(.8f), Metrics.surfaceShape)
        .padding(horizontal = Space.compact, vertical = Space.small), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).press { go("rx") }
            .heightIn(min = Metrics.touch), verticalAlignment = Alignment.CenterVertically) {
            Glyph(if (ready) Mark.Check else Mark.Upload, DeepTeal, Metrics.smallIcon)
            Column(Modifier.weight(1f).padding(horizontal = Space.compact)) {
                Text(when { state.approved -> "Prescription approved"; ready -> "Review prescription"; else -> "Upload prescription" },
                    color = DeepTeal, style = MaterialTheme.typography.labelLarge)
                if (!compact) Text(if (ready) "Simulated review · Local only" else "Demo only · Select a sample file",
                    style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            if (compact) Text("Local only", Modifier.padding(end = Space.compact), color = Muted, style = MaterialTheme.typography.bodySmall)
            Glyph(Mark.Next, Teal, 17.dp)
        }
    }
}

@Composable
fun StoreDialog(title: String, state: PharmacyState, model: PharmacyViewModel,
                dismiss: () -> Unit, apply: (Filters) -> Unit) {
    val current = state.search.filters
    var stock by rememberSaveable { mutableStateOf(current.inStock) }
    var noRx by rememberSaveable { mutableStateOf(current.noRx) }
    var sort by rememberSaveable { mutableStateOf(current.sort) }
    AlertDialog(onDismissRequest = dismiss, title = { Text(title) }, containerColor = Paper, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            when (title) {
                "Filters" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("In stock only", Modifier.weight(1f))
                        Switch(stock, { stock = it }, Modifier.semantics { contentDescription = "In stock only" })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("No prescription needed", Modifier.weight(1f))
                        Switch(noRx, { noRx = it }, Modifier.semantics { contentDescription = "No prescription needed" })
                    }
                    Text("Sort by", Modifier.padding(top = Space.regular), fontWeight = FontWeight.Bold)
                    Sort.entries.forEach {
                        Row(Modifier.fillMaxWidth().press { sort = it }.heightIn(min = Metrics.touch),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(sort == it, null)
                            Text(it.label, Modifier.padding(start = Space.compact))
                        }
                    }
                }
                "Notifications" -> Text(when {
                    !state.alerts -> "Order updates are off. Enable them in Settings."
                    state.orders.isEmpty() -> "You’re all caught up."
                    else -> "Order #${state.orders.first().number} · ${stages[state.orders.first().stage(System.currentTimeMillis())]}"
                })
            }
        }
    }, confirmButton = {
        TextButton({
            if (title == "Filters") apply(Filters(stock, noRx, sort))
            dismiss()
        }) { Text(if (title == "Filters") "Apply filters" else "Done") }
    }, dismissButton = {
        if (title == "Filters") TextButton({ apply(Filters()); dismiss() }) { Text("Reset") }
    })
}

@Composable
fun Cart(state: PharmacyState, model: PharmacyViewModel, back: () -> Unit, go: Go) {
    LazyColumn(Modifier.fillMaxSize().safeDrawingPadding().wrapContentWidth().widthIn(max = 620.dp),
        contentPadding = PaddingValues(Space.gutter), verticalArrangement = Arrangement.spacedBy(Space.regular)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoundButton(Mark.Back, "Back", action = back)
                Text("Your cart", Modifier.padding(start = Space.regular), style = MaterialTheme.typography.titleLarge)
            }
        }
        if (state.cart.isEmpty()) {
            item {
                Text("Your cart is empty.", Modifier.fillMaxWidth().padding(vertical = Space.section))
                Action("Continue browsing", Modifier.fillMaxWidth(), action = back)
            }
        } else {
            items(state.cart.keys.toList(), key = { it.id }) { item ->
                val count = state.cart.getValue(item)
                Column(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(28.dp)).padding(Space.compact)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(item.image, null, Modifier.width(Metrics.thumbnail).aspectRatio(.81f).clip(Metrics.thumbnailShape),
                            contentScale = ContentScale.Crop)
                        Column(Modifier.weight(1f).padding(horizontal = Space.compact)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("₹${item.price} per pack", color = Muted)
                        }
                        RoundButton(Mark.Close, "Remove ${item.name}") { model.setCount(item, 0) }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = Space.compact),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("₹${item.price * count}", style = MaterialTheme.typography.titleMedium)
                        Box(Modifier.background(Mint, CircleShape)) {
                            Quantity(count) { model.setCount(item, it) }
                        }
                    }
                }
            }
            if (state.cart.keys.any { it.prescription }) {
                item {
                    if (state.needsPrescription) Text("Prescription required", Modifier.padding(bottom = Space.small))
                    Prescription(state, go = go)
                }
            }
            item {
                LinkRow("Delivery address", state.location) { go("addresses") }
                Text("Total  ₹${state.cart.cost}", Modifier.padding(vertical = Space.regular),
                    style = MaterialTheme.typography.titleLarge)
                Action("Continue to checkout", Modifier.fillMaxWidth(), enabled = !state.needsPrescription) {
                    go("checkout")
                }
                Text("No payment, upload or delivery will take place.", Modifier.padding(top = Space.compact),
                    color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

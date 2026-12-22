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
import android.net.Uri
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*

// Import a bounded private copy. Picker grants can disappear on process restart.
private fun importSample(context: Context, uri: Uri): String {
    val pdf = context.contentResolver.getType(uri) == "application/pdf"
    val file = File.createTempFile("rx-", if (pdf) ".pdf" else ".image", context.noBackupFilesDir)
    try {
        requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
            file.outputStream().use { out ->
                val buffer = ByteArray(16384)
                var total = 0
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= 10 * 1024 * 1024)
                    out.write(buffer, 0, n)
                }
                require(total > 0)
            }
        }
        if (pdf) {
            require(file.inputStream().use { it.readNBytesCompat() } == "%PDF-")
        } else {
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(file.path, bounds)
            require(bounds.outWidth > 0 && bounds.outHeight > 0)
        }
        return file.name
    } catch (failure: Exception) {
        file.delete()
        throw failure
    }
}

private fun java.io.InputStream.readNBytesCompat() = String(ByteArray(5).also {
    java.io.DataInputStream(this).readFully(it)
})

@Composable
fun PrescriptionScreen(s: PharmacyState, model: PharmacyViewModel, back: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val receive: (Uri?) -> Unit = { uri ->
        if (uri != null) scope.launch {
            busy = true
            failed = false
            try {
                model.attach(withContext(Dispatchers.IO) { importSample(context, uri) })
            } catch (failure: Exception) { failed = true }
            finally { busy = false }
        }
    }
    val documents = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), receive)
    val photos = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia(), receive)
    Screen("Prescription", back) {
        Text("Choose a sample image or PDF up to 10 MB. It stays on this device. No real pharmacist will see it.", color = Muted)
        if (s.attachment == null) {
            Action("Choose photo", Modifier.fillMaxWidth(), Mark.Upload, enabled = !busy) {
                photos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            Action("Browse files", Modifier.fillMaxWidth(), secondary = true, enabled = !busy) {
                documents.launch(arrayOf("image/*", "application/pdf"))
            }
            TextButton({ model.attach("sample") }, enabled = !busy) { Text("Use demo prescription") }
        } else {
            Panel {
                if (s.attachment.endsWith(".image")) AsyncImage(File(context.noBackupFilesDir, s.attachment),
                    "Selected prescription", Modifier.fillMaxWidth().height(180.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(when {
                            s.attachment == "sample" -> "Demo prescription"
                            s.attachment.endsWith(".pdf") -> "PDF attached"
                            else -> "Photo attached"
                        }, style = MaterialTheme.typography.titleMedium)
                        Text("Local copy · Removed after checkout", color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    RoundButton(Mark.Close, "Remove attachment", Mint) { model.attach(null) }
                }
                s.cart.filterKeys { it.prescription }.forEach { (item, qty) ->
                    Text("${item.name} · ${item.pack} × $qty")
                }
            }
            when {
                !s.hasRx -> Text("Add prescription medicines to your cart to start the simulated review.")
                s.approved -> Text("Approved by simulated pharmacist", color = DeepTeal, style = MaterialTheme.typography.titleMedium)
                s.review > 0 -> {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text("Simulated pharmacist review in progress")
                }
                else -> Action("Submit for review", Modifier.fillMaxWidth()) { model.submitReview(System.currentTimeMillis()) }
            }
            Action("Done", Modifier.fillMaxWidth(), secondary = true, action = back)
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (failed) Text("Couldn’t open that file. Choose a readable image or PDF under 10 MB.")
    }
}

@Composable
fun Checkout(s: PharmacyState, model: PharmacyViewModel, go: Go, back: () -> Unit, confirm: (Order) -> Unit) {
    var payment by rememberSaveable { mutableStateOf("") }
    Screen("Checkout", back) {
        if (s.cart.isEmpty()) return@Screen
        Panel {
            LinkRow("Deliver to " + (s.addresses.firstOrNull()?.label ?: "a new address"),
                s.addresses.firstOrNull()?.full ?: "Add a delivery address") { go("addresses") }
            HorizontalDivider(color = Mint)
            Text("Express delivery · Free", color = DeepTeal, style = MaterialTheme.typography.labelLarge)
            Text("Demo estimate · 20–30 min after confirmation", style = MaterialTheme.typography.bodyMedium)
        }
        if (s.hasRx) LinkRow(if (s.approved) "Simulated pharmacist approved" else "Review prescription") { go("rx") }
        Text("Payment method", style = MaterialTheme.typography.titleMedium)
        Panel {
            payments.forEach { method ->
                Row(Modifier.fillMaxWidth().heightIn(min = Metrics.touch).semantics { selected = method == payment }
                    .press { payment = method }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(method == payment, null)
                    Text(method, Modifier.padding(start = Space.compact))
                }
            }
        }
        Panel {
            s.cart.forEach { (item, count) ->
                Row {
                    Text("${item.name} · ${item.pack} × $count", Modifier.weight(1f))
                    Text("₹${item.price * count}")
                }
            }
            HorizontalDivider(color = Mint)
            Text("Total  ₹${s.cart.cost}", style = MaterialTheme.typography.titleLarge)
        }
        Text("Simulated payment only. No money or goods will change hands.", color = Muted)
        Action("Place demo order", Modifier.fillMaxWidth(),
            enabled = payment.isNotBlank() && !s.needsPrescription && s.addresses.isNotEmpty()) {
            model.checkout(payment)?.let(confirm)
        }
    }
}

@Composable
fun rememberTime(): Long {
    val clock by produceState(System.currentTimeMillis()) {
        while (true) { delay(5000); value = System.currentTimeMillis() }
    }
    return clock
}

private val timestamp = DateTimeFormatter.ofPattern("d MMM, h:mm a").withZone(ZoneId.systemDefault())

@Composable
fun OrderRow(order: Order, go: Go) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
            AsyncImage(order.items.keys.first().image, null, Modifier.size(Metrics.avatar).clip(Metrics.thumbnailShape),
                contentScale = ContentScale.Crop)
            Column(Modifier.weight(1f)) {
                Text(stages[order.stage(rememberTime())], color = DeepTeal, style = MaterialTheme.typography.titleMedium)
                Text("#${order.number} · ₹${order.items.cost} · ${timestamp.format(Instant.ofEpochMilli(order.created))}",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        LinkRow("Track order", order.items.keys.joinToString { it.name }) { go("track/${order.number}") }
    }
}

@Composable
fun OrderScreen(order: Order, confirmation: Boolean, back: () -> Unit, track: () -> Unit, history: () -> Unit) {
    val stage = order.stage(rememberTime())
    Screen(if (confirmation) "Order confirmed" else "Track order", back) {
        if (confirmation) {
            Box(Modifier.size(80.dp).background(Turquoise, CircleShape).align(Alignment.CenterHorizontally),
                Alignment.Center) { Glyph(Mark.Check, Ink, 40.dp) }
            Editorial("Thank you", "Order #${order.number}", 32)
            Text("This is a simulation. No payment was taken and no delivery will be made.", color = Muted)
            Action("Track order", Modifier.fillMaxWidth(), action = track)
        } else {
            Text("Demo order #${order.number}", style = MaterialTheme.typography.titleMedium)
            Panel {
                stages.forEachIndexed { i, label ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
                        Box(Modifier.size(Space.large).background(if (i <= stage) Turquoise else Mint, CircleShape),
                            Alignment.Center) {
                            if (i <= stage) Glyph(Mark.Check, Ink, Metrics.smallIcon) else Text((i+1).toString())
                        }
                        Text(label, color = if (i <= stage) Ink else Muted,
                            fontWeight = if (i == stage) FontWeight.Bold else FontWeight.Normal)
                    }
                }
                Text(if (stage == stages.lastIndex) "Demo delivery complete" else "Simulation advances one stage per minute.",
                    color = DeepTeal)
            }
        }
        Panel {
            Text(order.location, style = MaterialTheme.typography.labelLarge)
            Text(timestamp.format(Instant.ofEpochMilli(order.created)), color = Muted)
            order.items.forEach { (item, count) -> Text("${item.name} · ${item.pack} × $count") }
            if (order.approved) Text("Simulated pharmacist approved", color = DeepTeal)
            Text("₹${order.items.cost} · ${order.payment}", style = MaterialTheme.typography.titleMedium)
        }
        Action("View all orders", Modifier.fillMaxWidth(), secondary = true, action = history)
    }
}

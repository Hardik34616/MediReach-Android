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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay

typealias Go = (String) -> Unit

@Composable
fun Screen(title: String, back: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Mint).safeDrawingPadding().imePadding()
        .wrapContentWidth().widthIn(max = 600.dp).fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Space.gutter, vertical = Space.compact),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.regular)) {
            RoundButton(Mark.Back, "Back", action = back)
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(Space.gutter),
            verticalArrangement = Arrangement.spacedBy(Space.regular), content = content)
    }
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Paper, Metrics.surfaceShape).padding(Space.gutter),
        verticalArrangement = Arrangement.spacedBy(Space.compact), content = content)
}

@Composable
fun Field(label: String, value: String, digits: Int = 0, change: (String) -> Unit) {
    OutlinedTextField(value, {
        change(if (digits > 0) it.filter { c -> c in '0'..'9' }.take(digits) else it.take(90))
    }, modifier = Modifier.fillMaxWidth().testTag(label), singleLine = true, label = { Text(label) },
        shape = Metrics.thumbnailShape, keyboardOptions = KeyboardOptions(
            keyboardType = if (digits > 0) KeyboardType.Number else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Paper, unfocusedContainerColor = Paper))
}

@Composable
fun LinkRow(label: String, sub: String = "", action: () -> Unit) {
    Row(Modifier.fillMaxWidth().press(action = action).heightIn(min = Metrics.touch),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            if (sub.isNotEmpty()) Text(sub, color = Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Glyph(Mark.Next, DeepTeal, Metrics.smallIcon)
    }
}

@Composable
fun AccountFlow(register: Boolean, model: PharmacyViewModel, back: () -> Unit, done: () -> Unit) {
    var phone by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var input by rememberSaveable { mutableStateOf("") }
    var verified by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }
    var create by rememberSaveable { mutableStateOf(register) }
    val goBack = {
        if (verified) verified = false else if (code.isNotBlank()) code = "" else back()
        error = ""
        input = ""
    }
    androidx.activity.compose.BackHandler(code.isNotEmpty(), goBack)
    fun issue() {
        input = ""
        error = ""
        code = kotlin.random.Random.nextInt(100000, 1000000).toString()
    }
    if (verified) {
        ProfileEditor("", 0, goBack) { name, avatar ->
            model.signIn(phone, name, avatar)
            done()
        }
        return
    }
    val otp = code.isNotEmpty()
    Screen(if (otp) "Verification" else if (create) "Sign up" else "Phone sign-in", goBack) {
        Editorial(if (otp) "Enter your" else "Your mobile", if (otp) "six-digit code" else "number", 32)
        if (!otp) {
            Text("Use a sample Indian number for this local demo. No SMS will be sent.", color = Muted)
            Field("Mobile number (+91)", phone, 10) { phone = it; error = "" }
            Action("Get demo code", Modifier.fillMaxWidth(), enabled = phone.length == 10) {
                when {
                    create && model.exists(phone) -> error = "This number is registered. Sign in below."
                    !create && !model.exists(phone) -> error = "No account found. Create one below."
                    else -> issue()
                }
            }
            TextButton({ create = !create; error = "" }) {
                Text(if (create) "Sign in instead" else "Create an account")
            }
        } else {
            Text("Verifying +91 $phone", color = Muted)
            Panel {
                Text("Simulated OTP", color = DeepTeal)
                Text(code, Modifier.testTag("otp"), style = MaterialTheme.typography.headlineSmall)
            }
            Field("Verification code", input, 6) { input = it; error = "" }
            Action("Verify code", Modifier.fillMaxWidth(), enabled = input.length == 6) {
                if (input != code) error = "That code didn’t match. Try again."
                else if (create) verified = true
                else { model.signIn(phone); done() }
            }
            TextButton({ issue() }) { Text("Resend code") }
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun ProfileEditor(initial: String, avatar: Int, back: () -> Unit, save: (String, Int) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    var choice by rememberSaveable { mutableIntStateOf(avatar) }
    Screen(if (initial.isEmpty()) "Your profile" else "Edit profile", back) {
        AsyncImage(portraits[choice], null, Modifier.align(Alignment.CenterHorizontally)
            .size(128.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        Text("Choose an avatar", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Space.small)) {
            portraits.forEachIndexed { index, photo ->
                AsyncImage(photo, null, Modifier.size(Metrics.avatar).semantics {
                    contentDescription = "Avatar ${index+1}"
                    selected = choice == index
                }.press { choice = index }.border(2.dp, if (choice == index) DeepTeal else Color.Transparent,
                    CircleShape).padding(Space.tiny).clip(CircleShape), contentScale = ContentScale.Crop)
            }
        }
        Field("Display name", name) { name = it.take(24) }
        Text("This name appears in your greeting and profile.", color = Muted)
        Action(if (initial.isEmpty()) "Create profile" else "Save profile", Modifier.fillMaxWidth(),
            enabled = name.isNotBlank()) { save(name.trim(), choice) }
    }
}

@Composable
fun Profile(state: PharmacyState, go: Go, orders: () -> Unit, signOut: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.regular)) {
        Avatar(state.portrait)
        Column {
            Text(state.name, style = MaterialTheme.typography.titleLarge)
            Text(if (state.account == "google") "Google demo account" else "+91 ${state.account}", color = Muted)
        }
    }
    Panel {
        LinkRow("Edit profile", "Name and avatar") { go("edit") }
        LinkRow("Delivery addresses", state.location) { go("addresses") }
        LinkRow("My prescriptions", if (state.attachment == null) "No file attached" else "One local attachment") { go("rx") }
        LinkRow("My orders", action = orders)
        LinkRow("Settings") { go("settings") }
    }
    TextButton(signOut) { Text("Sign out") }
}

@Composable
fun Settings(s: PharmacyState, model: PharmacyViewModel, back: () -> Unit) {
    Screen("Settings", back) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("In-app order updates", Modifier.weight(1f))
                Switch(s.alerts, { model.preferences(it, s.haptics) }, Modifier.semantics { contentDescription = "Order updates" })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Quantity haptics", Modifier.weight(1f))
                Switch(s.haptics, { model.preferences(s.alerts, it) }, Modifier.semantics { contentDescription = "Quantity feedback" })
            }
        }
        Text("Local demo", style = MaterialTheme.typography.titleMedium)
        Text("Profiles, orders and sample files stay on this device after sign-out. Use sample data only. Clear app storage to erase all accounts.", color = Muted)
    }
}

@Composable
fun Addresses(s: PharmacyState, model: PharmacyViewModel, back: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(-2) }
    val original = s.addresses.getOrNull(index)
    val editing = index != -2
    val exit = { if (editing) index = -2 else back() }
    androidx.activity.compose.BackHandler(editing, exit)
    key(index) {
        Screen(if (!editing) "Delivery addresses" else if (original == null) "New address" else "Edit address", exit) {
            if (editing) {
                var label by rememberSaveable { mutableStateOf(original?.label ?: "Home") }
                var street by rememberSaveable { mutableStateOf(original?.street.orEmpty()) }
                var city by rememberSaveable { mutableStateOf(original?.city.orEmpty()) }
                var pin by rememberSaveable { mutableStateOf(original?.pin.orEmpty()) }
                Field("Label", label) { label = it.take(24) }
                Field("Flat, building and street", street) { street = it }
                Field("Locality and city", city) { city = it }
                Field("PIN code", pin, 6) { pin = it }
                Action("Save and select", Modifier.fillMaxWidth(),
                    enabled = listOf(label, street, city).all { it.isNotBlank() } && pin.length == 6 && pin.first() != '0') {
                    model.address(Address(label.trim(), street.trim(), city.trim(), pin), original)
                    back()
                }
            } else {
                if (s.addresses.isEmpty()) Text("Add a sample delivery address to check out.", color = Muted)
                s.addresses.forEachIndexed { i, address ->
                    Panel {
                        LinkRow(address.label + if (i == 0) " · Selected" else "", address.full) {
                            model.address(address)
                            back()
                        }
                        Row {
                            TextButton({ index = i }) { Text("Edit") }
                            TextButton({ model.address(null, address) }) { Text("Remove") }
                        }
                    }
                }
                Action("Add address", Modifier.fillMaxWidth(), Mark.Plus) { index = -1 }
            }
        }
    }
}

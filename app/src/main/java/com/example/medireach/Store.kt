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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.layer.*
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource

private enum class Page(val icon: Mark) {
    Home(Mark.Home), Medicines(Mark.Medicine), Orders(Mark.Orders), Profile(Mark.Profile)
}

@Composable
fun Store(state: PharmacyState, model: PharmacyViewModel, go: Go, showOrders: Boolean, consume: () -> Unit,
          cart: () -> Unit, open: (Medicine) -> Unit, signOut: () -> Unit, photo: Photo) {
    var page by rememberSaveable { mutableStateOf(Page.Home) }
    var panel by rememberSaveable { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val lists = Page.entries.map { rememberLazyListState() }
    val cards = rememberLazyListState()
    val chips = rememberLazyListState()
    LaunchedEffect(state.search.category, page) {
        if (page == Page.Home || page == Page.Medicines) {
            val index = categories.indexOf(state.search.category)
            if (index >= 0 && chips.layoutInfo.visibleItemsInfo.none { it.index == index }) chips.scrollToItem(index)
        }
    }
    LaunchedEffect(showOrders) {
        if (showOrders) { page = Page.Orders; consume() }
    }
    BackHandler(page != Page.Home) { page = Page.Home }
    val behind = rememberGraphicsLayer()
    BoxWithConstraints(Modifier.fillMaxSize().background(Mint).safeDrawingPadding()) {
            val side = maxOf(Space.gutter, (maxWidth - 650.dp) / 2)
            val cardWidth = minOf(maxWidth * .63f, 305.dp, ((maxHeight - 534.dp) * .81f).coerceAtLeast(210.dp))
            val headline = (maxWidth.value * .088f).toInt().coerceIn(28, 40)
            val home = page == Page.Home
            val shop = home || page == Page.Medicines
            val inset = Modifier.padding(horizontal = side)
            val search = state.search
            val matches = remember(search) { search.results() }
            val scaledWidth = maxWidth / androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
            val columns = when {
                scaledWidth >= 580.dp -> 3
                scaledWidth < 320.dp -> 1
                else -> 2
            }
            val grid = remember(matches, columns) { matches.drop(FEATURED_LIMIT).chunked(columns) }
            fun update(value: Search) {
                model.search(value)
                cards.requestScrollToItem(0)
            }
            LazyColumn(Modifier.fillMaxSize().drawWithContent {
                behind.record { this@drawWithContent.drawContent() }
                drawLayer(behind)
            }, state = lists[page.ordinal],
                contentPadding = PaddingValues(top = Space.regular, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(Space.compact)) {
                item {
                    Row(inset.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
                        if (home) {
                            Box(Modifier.semantics { contentDescription = "My profile" }.press { page = Page.Profile }) {
                                Avatar(state.portrait)
                            }
                            Column(Modifier.weight(1f).press { go("addresses") }) {
                                Text("Hi, ${state.name}", maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Glyph(Mark.Pin, Muted, Space.compact)
                                    Spacer(Modifier.width(Space.tiny))
                                    Text(state.location, style = MaterialTheme.typography.bodySmall, color = Muted,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            RoundButton(Mark.Bell, "Notifications") { panel = "Notifications" }
                        } else {
                            Text(page.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                            if (page == Page.Medicines) TextButton({
                                focus.clearFocus()
                                go("categories")
                            }) { Text("Categories") }
                        }
                        if (!home || state.cart.isNotEmpty()) CartButton(state.cart.values.sum(), cart)
                    }
                }
                if (home) item { Box(inset) { Editorial("Find your", "medicines", headline) } }
                if (shop) {
                    item {
                        SearchBar(search, inset, { update(search.copy(term = it)) }) {
                            focus.clearFocus()
                            panel = "Filters"
                        }
                    }
                    item {
                        LazyRow(state = chips, contentPadding = PaddingValues(horizontal = side),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(categories) { category ->
                                Choice(category, search.category == category,
                                    Modifier.widthIn(min = if (category == "All") 66.dp else 94.dp)) {
                                    focus.clearFocus()
                                    update(search.copy(category = category))
                                }
                            }
                        }
                    }
                    if (matches.isEmpty()) {
                        item {
                            Column(inset.fillMaxWidth().padding(vertical = Space.section),
                                horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No matching medicines", style = MaterialTheme.typography.titleMedium)
                                TextButton({ update(Search()) }) { Text("Clear search and filters") }
                            }
                        }
                    } else if (home) {
                        item {
                            LazyRow(state = cards, contentPadding = PaddingValues(horizontal = side),
                                horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
                                items(matches.take(FEATURED_LIMIT), key = { it.id }) { item ->
                                    ProductCard(item, Modifier.width(cardWidth), photo) { focus.clearFocus(); open(item) }
                                }
                            }
                        }
                    } else {
                        items(matches, key = { it.id }) { item ->
                            Row(inset.fillMaxWidth().press { focus.clearFocus(); open(item) }
                                .padding(vertical = Space.tiny),
                                verticalAlignment = Alignment.CenterVertically) {
                                photo(item, Modifier.width(Metrics.thumbnail).aspectRatio(.81f).clip(Metrics.thumbnailShape))
                                Column(Modifier.weight(1f).padding(horizontal = Space.compact)) {
                                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                                    Text(item.pack, style = MaterialTheme.typography.bodyMedium, color = Muted)
                                    Text("₹${item.price}  ·  " + when { !item.available -> "Sold out"; item.prescription -> "Rx required"; else -> "In stock" },
                                        color = DeepTeal, style = MaterialTheme.typography.labelMedium)
                                }
                                if (item.available) {
                                    val count = state.cart[item] ?: 0
                                    RoundButton(if (count > 0) Mark.Bag else Mark.Plus,
                                        if (count > 0) "View cart" else "Add ${item.name} ${item.pack}",
                                        if (count > 0) Turquoise else Paper) {
                                        if (count > 0) cart() else model.setCount(item, 1)
                                    }
                                }
                            }
                        }
                    }
                    item { Prescription(state, inset, compact = true, go = go) }
                    if (home && grid.isNotEmpty()) {
                        item {
                            Row(inset.fillMaxWidth().padding(top = Space.compact),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("More medicines", Modifier.weight(1f).semantics { heading() },
                                    style = MaterialTheme.typography.titleMedium)
                                Text("Demo ratings", color = Muted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        items(grid, key = { "row-" + it.first().id }) { row ->
                            Row(inset.fillMaxWidth().height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
                                row.forEach { product ->
                                    GridMedicine(product, Modifier.weight(1f).fillMaxHeight(), photo,
                                        inCart = product in state.cart,
                                        open = { focus.clearFocus(); open(product) },
                                        add = {
                                            focus.clearFocus()
                                            if (product in state.cart) cart() else model.setCount(product, 1)
                                        })
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    if (!home) item { DemoNote(inset) }
                } else if (page == Page.Profile) {
                    item {
                        Column(inset.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(Space.compact)) {
                            Profile(state, go, { page = Page.Orders }, signOut)
                        }
                    }
                } else {
                    if (state.orders.isEmpty()) item {
                        Column(inset, verticalArrangement = Arrangement.spacedBy(Space.regular)) {
                            Text("No orders yet", style = MaterialTheme.typography.titleMedium)
                            Action("Browse medicines") { page = Page.Medicines }
                        }
                    }
                    items(state.orders, key = { it.number }) { order ->
                        Box(inset) { OrderRow(order, go) }
                    }
                }
            }
            GlassDock(page, behind, Modifier.align(Alignment.BottomCenter)) {
                focus.clearFocus()
                if (page == it) lists[it.ordinal].requestScrollToItem(0)
                page = it
            }
    }
    panel?.let { title ->
        StoreDialog(title, state, model, { panel = null }) {
            cards.requestScrollToItem(0)
            model.search(state.search.copy(filters = it))
        }
    }
}

@Composable
private fun SearchBar(search: Search, modifier: Modifier, onText: (String) -> Unit, filters: () -> Unit) {
    val focus = LocalFocusManager.current
    Row(modifier.fillMaxWidth().background(Paper, CircleShape).padding(Space.small),
        verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(Space.compact))
        Glyph(Mark.Search, Slate, Metrics.smallIcon)
        Spacer(Modifier.width(Space.compact))
        BasicTextField(search.term, onText, Modifier.weight(1f).semantics { contentDescription = "Search medicines" },
            singleLine = true, textStyle = MaterialTheme.typography.bodyLarge.copy(color = Ink),
            cursorBrush = SolidColor(Teal), keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            decorationBox = { field ->
                Box(Modifier.heightIn(min = Metrics.touch), contentAlignment = Alignment.CenterStart) {
                    if (search.term.isEmpty()) Text("Search medicines", color = Muted)
                    field()
                }
            })
        if (search.term.isNotEmpty()) RoundButton(Mark.Close, "Clear search") { onText("") }
        RoundButton(Mark.Filter, "Filters", if (search.filters == Filters()) Ink else Teal, Paper, action = filters)
    }
}

@Composable
private fun ProductCard(item: Medicine, modifier: Modifier, photo: Photo, open: () -> Unit) {
    Box(modifier.aspectRatio(.81f).press(action = open).clip(Metrics.heroShape).background(DeepTeal)) {
        photo(item, Modifier.matchParentSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to Ink.copy(if (item.id.contains("_")) .8f else .42f), .36f to Color.Transparent, .77f to Color.Transparent, 1f to Ink.copy(.32f))))
        Row(Modifier.fillMaxWidth().padding(Space.regular), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(item.name, color = Paper, style = MaterialTheme.typography.titleMedium)
                Text("₹${item.price}  ·  ${item.pack}", color = Paper, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            Box(Modifier.size(Metrics.touch).background(Paper.copy(.18f), CircleShape)
                .border(1.dp, Paper.copy(.3f), CircleShape), Alignment.Center) { Glyph(Mark.Arrow, Paper) }
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(Space.compact),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.weight(1f, fill = false).background(Ink.copy(.75f), CircleShape)
                .padding(horizontal = Space.compact, vertical = Space.small),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).background(if (item.available) Turquoise else Paper, CircleShape))
                Spacer(Modifier.width(Space.tiny))
                Text(if (item.available) "In stock" else "Sold out", color = Paper, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.width(Space.tiny))
            Row(Modifier.background(Paper.copy(.94f), CircleShape).padding(Space.small),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.tiny)) {
                Text("Demo", style = MaterialTheme.typography.bodySmall, color = Muted)
                Rating(item)
            }
        }
    }
}

@Composable
private fun GlassDock(page: Page, behind: GraphicsLayer, modifier: Modifier, select: (Page) -> Unit) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.padding(bottom = Space.small).widthIn(max = 480.dp).fillMaxWidth(.92f)
        .shadow(8.dp, CircleShape, ambientColor = DeepTeal, spotColor = DeepTeal)
        .clip(CircleShape).onGloballyPositioned { offset = it.positionInParent() }) {
        // Sample the scrolling layer only inside the capsule. Keep controls sharp.
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            Box(Modifier.matchParentSize().background(Mint).blur(18.dp).drawBehind {
                translate(-offset.x, -offset.y) { drawLayer(behind) }
            })
        }
        val glass = Brush.verticalGradient(listOf(Paper.copy(.96f), Paper.copy(.87f), Mint.copy(.91f)))
        SlidingTabs(page.ordinal, Page.entries.size, Turquoise.copy(.23f),
            Modifier.fillMaxWidth().background(glass)
                .border(1.dp, Paper.copy(.94f), CircleShape).padding(6.dp).clip(CircleShape)) {
            Page.entries.forEach { tab ->
                val active = page == tab
                val color by animateColorAsState(if (active) DeepTeal else Ink, tween(150), label = "Tab color")
                Column(Modifier.weight(1f).heightIn(min = 62.dp)
                    .semantics { contentDescription = tab.name }
                    .selectable(active, interactionSource = remember { MutableInteractionSource() },
                        indication = null, role = Role.Tab) { select(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)) {
                    Glyph(tab.icon, color, Metrics.icon)
                    Text(tab.name, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.bodySmall,
                        color = color, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun Rating(item: Medicine) {
    val score = item.sampleRating ?: return
    Row(Modifier.clearAndSetSemantics { contentDescription = "Demo rating $score out of 5" },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.tiny)) {
        Glyph(Mark.Star, DeepTeal, Space.compact)
        Text(score, style = MaterialTheme.typography.bodySmall, color = Ink, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GridMedicine(item: Medicine, modifier: Modifier, photo: Photo,
                         inCart: Boolean, open: () -> Unit, add: () -> Unit) {
    Column(modifier.press(action = open).clip(Metrics.surfaceShape).background(Paper)) {
        Box {
            photo(item, Modifier.fillMaxWidth().aspectRatio(1.05f))
            if (item.prescription || !item.available) {
                Text(if (item.available) "Rx" else "Sold out",
                    Modifier.padding(Space.small).background(Ink.copy(.82f), CircleShape)
                        .padding(horizontal = Space.small, vertical = Space.tiny),
                    color = Paper, style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(Modifier.padding(horizontal = Space.compact).padding(top = Space.compact)) {
            Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(item.summary, color = Muted, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth().padding(top = Space.tiny), verticalAlignment = Alignment.CenterVertically) {
                Text(item.pack, Modifier.weight(1f), color = Muted, style = MaterialTheme.typography.bodySmall)
                Rating(item)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(start = Space.compact, end = Space.small, bottom = Space.small,
            top = Space.small), verticalAlignment = Alignment.CenterVertically) {
            Text("₹${item.price}", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (item.available) RoundButton(if (inCart) Mark.Bag else Mark.Plus,
                if (inCart) "View cart" else "Add ${item.name} ${item.pack}",
                if (inCart) Turquoise else Mint, DeepTeal, action = add)
        }
    }
}

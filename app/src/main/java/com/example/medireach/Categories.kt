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
import androidx.compose.foundation.lazy.grid.*

@Composable
fun Categories(back: () -> Unit, select: (String) -> Unit) {
    val catalogueByCategory = remember {
        categories.associateWith { Search(category = it).results() }
    }
    LazyVerticalGrid(GridCells.Adaptive(148.dp),
        Modifier.fillMaxSize().background(Mint).safeDrawingPadding(),
        contentPadding = PaddingValues(Space.gutter),
        verticalArrangement = Arrangement.spacedBy(Space.regular),
        horizontalArrangement = Arrangement.spacedBy(Space.compact)) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.regular)) {
                RoundButton(Mark.Back, "Back", action = back)
                Text("Categories", style = MaterialTheme.typography.titleLarge)
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LinkRow("All medicines", "${catalogue.distinctBy { it.name }.size} products · ${catalogue.size} demo packs") { select("All") }
        }
        items(categories.drop(1), key = { it }) { category ->
            val list = catalogueByCategory.getValue(category)
            val cover = when (category) {
                "Tablets" -> R.drawable.pack0
                "Prescription" -> R.drawable.cardova
                else -> list.first().image
            }
            Column(Modifier.press { select(category) }.clip(Metrics.surfaceShape).background(Paper)) {
                AsyncImage(cover, null, Modifier.fillMaxWidth().aspectRatio(1.32f),
                    contentScale = ContentScale.Crop, alignment = Alignment.Center)
                Column(Modifier.padding(Space.compact)) {
                    Text(category, style = MaterialTheme.typography.labelLarge)
                    Text(if (list.size == 1) "1 pack" else "${list.size} packs", color = Muted,
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

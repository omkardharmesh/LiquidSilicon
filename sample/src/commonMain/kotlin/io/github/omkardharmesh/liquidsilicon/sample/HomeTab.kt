package io.github.omkardharmesh.liquidsilicon.sample

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.omkardharmesh.liquidsilicon.GlassButton
import io.github.omkardharmesh.liquidsilicon.GlassContainer
import io.github.omkardharmesh.liquidsilicon.GlassIcon
import io.github.omkardharmesh.liquidsilicon.GlassIconButton
import io.github.omkardharmesh.liquidsilicon.GlassShape
import io.github.omkardharmesh.liquidsilicon.GlassStyle
import io.github.omkardharmesh.liquidsilicon.GlassSurface
import io.github.omkardharmesh.liquidsilicon.GlassText
import io.github.omkardharmesh.liquidsilicon.glassButton
import io.github.omkardharmesh.liquidsilicon.glassContentColor
import io.github.omkardharmesh.liquidsilicon.layerBackdrop
import io.github.omkardharmesh.liquidsilicon.rememberGlassState
import io.github.omkardharmesh.liquidsilicon.rememberLayerBackdrop
import kotlin.math.roundToInt

private val HomeBase = Color(0xFF0B0B10)

/** The background scrolls at half speed, so content keeps moving under the glass while you scroll. */
private const val Parallax = 0.5f

private val TopBarHeight = 60.dp
private val SectionLabel = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold)
private val TileLabel = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
private val TileHint = TextStyle(fontSize = 11.sp)

@Composable
internal fun HomeBackground(scroll: ScrollState) {
    Column(
        Modifier
            .fillMaxSize()
            .background(HomeBase)
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .graphicsLayer { translationY = -scroll.value * Parallax }
    ) {
        Artworks.forEachIndexed { index, art ->
            ArtworkCanvas(art, Modifier.fillMaxWidth().height(260.dp))
            when (index % 3) {
                0 -> WordBand(if (index == 0) listOf("REFRACT", "BEND") else listOf("BLUR", "GLOW"))
                1 -> GridBand()
            }
        }
    }
}

@Composable
internal fun BoxScope.HomeOverlay(scroll: ScrollState) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(top = TopBarHeight + 8.dp, bottom = TabBarClearance + 16.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        IntroCard()
        StylesSection()
        ShapesSection()
        ButtonsSection()
        MergingSection()
        AdaptiveSection()
        OverlaysSection()
    }
    // Fade behind the status bar and top bar so cards scrolling up don't show through as clutter.
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .background(Brush.verticalGradient(0.55f to HomeBase.copy(alpha = 0.9f), 1f to Color.Transparent))
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(TopBarHeight + 12.dp)
    )
    TopBar()
}

@Composable
private fun BoxScope.TopBar() {
    Row(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(TopBarHeight)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlassSurface(Modifier.height(44.dp)) {
            GlassText(
                "LiquidSilicon",
                Modifier.padding(horizontal = 18.dp),
                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Black)
            )
        }
        Spacer(Modifier.weight(1f))
        GlassIconButton(onClick = {}, icon = SampleIcons.Search, contentDescription = "Search", size = 44.dp)
        GlassIconButton(onClick = {}, icon = SampleIcons.Bell, contentDescription = "Notifications", size = 44.dp)
    }
}

@Composable
private fun IntroCard() {
    GlassSurface(Modifier.fillMaxWidth(), shape = GlassShape.Card, contentAlignment = Alignment.TopStart) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GlassText("Liquid glass for Compose", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Black))
            GlassText(
                "Everything under the glass is ordinary Compose content. Scroll to watch it bend.",
                style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                color = glassContentColor().copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassSurface(Modifier.height(30.dp)) {
            GlassText(title.uppercase(), Modifier.padding(horizontal = 14.dp), style = SectionLabel)
        }
        content()
    }
}

@Composable
private fun StylesSection() {
    Section("Styles") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StyleTile("Regular", "GlassStyle.Regular", GlassStyle.Regular, Modifier.weight(1f))
            StyleTile("Clear", "GlassStyle.Clear", GlassStyle.Clear, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StyleTile("Bar", "GlassStyle.Bar", GlassStyle.Bar, Modifier.weight(1f))
            StyleTile("Tinted", ".tint(color)", GlassStyle.Regular.tint(Accent), Modifier.weight(1f), Color.White)
        }
    }
}

@Composable
private fun StyleTile(label: String, hint: String, style: GlassStyle, modifier: Modifier, color: Color = Color.Unspecified) {
    GlassSurface(modifier.height(92.dp), shape = GlassShape.RoundedRect(22.dp), style = style) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GlassText(label, style = TileLabel, color = color)
            GlassText(hint, style = TileHint, color = if (color == Color.Unspecified) glassContentColor().copy(alpha = 0.65f) else color)
        }
    }
}

@Composable
private fun ShapesSection() {
    Section("Shapes") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassSurface(Modifier.weight(1f).height(56.dp), shape = GlassShape.Capsule) {
                GlassText("Capsule", style = TileLabel)
            }
            GlassSurface(Modifier.size(56.dp), shape = GlassShape.Circle) {
                GlassIcon(SampleIcons.Star, "Circle", size = 22.dp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSurface(Modifier.weight(1f).height(88.dp), shape = GlassShape.Card) {
                GlassText("Card", style = TileLabel)
            }
            GlassSurface(Modifier.weight(1f).height(88.dp), shape = GlassShape.RoundedRect(12.dp)) {
                GlassText("RoundedRect(12.dp)", style = TileLabel)
            }
        }
    }
}

@Composable
private fun ButtonsSection() {
    var taps by rememberSaveable { mutableIntStateOf(0) }
    var liked by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }
    Section("Buttons") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton(onClick = { taps++ }, modifier = Modifier.weight(1f).height(52.dp)) {
                GlassText("GlassButton", style = TileLabel)
            }
            val state = rememberGlassState()
            Box(
                Modifier.weight(1f).height(52.dp).glassButton(onClick = { taps++ }, state = state),
                contentAlignment = Alignment.Center
            ) {
                GlassText("Modifier.glassButton", style = TileLabel, color = state.contentColor)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassIconButton(
                onClick = { liked = !liked },
                icon = SampleIcons.Favorite,
                contentDescription = "Like",
                size = 52.dp,
                tint = if (liked) Color(0xFFFF375F) else Color.Unspecified
            )
            GlassIconButton(
                onClick = { saved = !saved },
                icon = SampleIcons.Bookmark,
                contentDescription = "Save",
                size = 52.dp,
                tint = if (saved) Color(0xFFFFD60A) else Color.Unspecified
            )
            GlassIconButton(onClick = { taps++ }, icon = SampleIcons.Share, contentDescription = "Share", size = 52.dp)
            Spacer(Modifier.weight(1f))
            GlassSurface(Modifier.height(36.dp)) {
                GlassText("$taps taps", Modifier.padding(horizontal = 14.dp), style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun MergingSection() {
    var merged by rememberSaveable { mutableStateOf(false) }
    // Split: circles are 32 dp apart (> spacing, separate). Merged: they overlap and melt into one shape.
    val step by animateDpAsState(
        targetValue = if (merged) 50.dp else 96.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 200f),
        label = "merge"
    )
    Section("Merging") {
        GlassContainer(Modifier.fillMaxWidth().height(72.dp), spacing = 24.dp, contentAlignment = Alignment.CenterStart) {
            listOf(SampleIcons.Favorite, SampleIcons.Star, SampleIcons.Share).forEachIndexed { index, icon ->
                Box(
                    Modifier
                        .offset(x = step * index)
                        .size(64.dp)
                        .glass(GlassShape.Circle, interactive = true),
                    contentAlignment = Alignment.Center
                ) {
                    GlassIcon(icon, null, size = 22.dp)
                }
            }
        }
        GlassButton(onClick = { merged = !merged }, modifier = Modifier.height(44.dp)) {
            GlassText(
                if (merged) "Split" else "Merge",
                Modifier.padding(horizontal = 22.dp),
                style = TileLabel
            )
        }
    }
}

@Composable
private fun AdaptiveSection() {
    val stripes = rememberLayerBackdrop()
    val transition = rememberInfiniteTransition(label = "adaptive")
    val position = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000), RepeatMode.Reverse),
        label = "position"
    )
    Section("Adaptive text") {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(24.dp))
        ) {
            // Custom backdrop: this glass sees only the white/black panel, not the page behind it.
            Row(Modifier.fillMaxSize().layerBackdrop(stripes)) {
                Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFFF2F2F7)))
                Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF111114)))
            }
            val pillWidth = 150.dp
            val travel = maxWidth - pillWidth - 24.dp
            GlassSurface(
                Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset((12.dp.toPx() + travel.toPx() * position.value).roundToInt(), 0) }
                    .width(pillWidth)
                    .height(56.dp),
                backdrop = stripes
            ) {
                GlassText("Always readable", style = TileLabel)
            }
        }
    }
}

@Composable
private fun OverlaysSection() {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var showSheet by rememberSaveable { mutableStateOf(false) }
    if (showDialog) GlassDialogDemo(onDismiss = { showDialog = false })
    if (showSheet) GlassBottomSheetDemo(onDismiss = { showSheet = false })
    Section("Dialog & bottom sheet") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassButton(onClick = { showDialog = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                GlassText("Dialog", style = TileLabel)
            }
            GlassButton(onClick = { showSheet = true }, modifier = Modifier.weight(1f).height(52.dp)) {
                GlassText("Bottom sheet", style = TileLabel)
            }
        }
    }
}

@Composable
private fun WordBand(words: List<String>) {
    Column(
        Modifier.fillMaxWidth().background(HomeBase).padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        words.forEachIndexed { index, word ->
            BasicText(
                word,
                style = TextStyle(
                    color = if (index == 0) Color.White else Accent,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 64.sp
                )
            )
        }
    }
}

@Composable
private fun GridBand() {
    Canvas(Modifier.fillMaxWidth().height(220.dp).background(Color(0xFF15151C))) {
        val step = 24.dp.toPx()
        val line = Color.White.copy(alpha = 0.35f)
        var x = 0f
        while (x <= size.width) {
            drawLine(line, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(line, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
            y += step
        }
    }
}

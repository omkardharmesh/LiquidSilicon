package io.github.omkardharmesh.liquidsilicon.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import io.github.omkardharmesh.liquidsilicon.GlassButton
import io.github.omkardharmesh.liquidsilicon.GlassScreen
import io.github.omkardharmesh.liquidsilicon.GlassShape
import io.github.omkardharmesh.liquidsilicon.GlassStyle
import io.github.omkardharmesh.liquidsilicon.GlassSurface
import io.github.omkardharmesh.liquidsilicon.GlassText
import io.github.omkardharmesh.liquidsilicon.glassButton
import io.github.omkardharmesh.liquidsilicon.rememberGlassState

private val OverlayTitle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
private val OverlayBody = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
private val OverlayButton = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

/**
 * Glass card in a Dialog window. No GlassScreen of its own: it refracts the screen behind the dialog
 * through the GlassScreen provided by the app (crosses the window boundary).
 */
@Composable
internal fun GlassDialogDemo(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            Modifier.fillMaxWidth(),
            shape = GlassShape.RoundedRect(28.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassText("Glass dialog", style = OverlayTitle)
                GlassText(
                    "This card lives in a separate Dialog window and refracts the screen behind it.",
                    style = OverlayBody
                )
                Spacer(Modifier.height(4.dp))
                ModifierButton("Close", Modifier.fillMaxWidth(), onDismiss)
            }
        }
    }
}

/**
 * Material3 bottom sheet whose content is wrapped in its own GlassScreen, so glass refracts the sheet's
 * content rather than the screen behind the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun GlassBottomSheetDemo(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF101018),
        // Handle and nav-bar inset are drawn inside the GlassScreen below, so its background fills the whole sheet.
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0) }
    ) {
        val navBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        GlassScreen(
            modifier = Modifier.fillMaxWidth().height(400.dp + navBar),
            background = {
                LiveScene(
                    Modifier.fillMaxSize(),
                    listOf(Color(0xFF101018), Color(0xFFFF375F), Color(0xFF5E5CE6), Color(0xFF64D2FF), Color(0xFFFF9F0A))
                )
            }
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 20.dp, end = 20.dp, bottom = 20.dp + navBar),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                GlassSurface(Modifier.fillMaxWidth(), shape = GlassShape.Card, contentAlignment = Alignment.TopStart) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassText("Glass bottom sheet", style = OverlayTitle)
                        GlassText("The sheet's content has its own GlassScreen.", style = OverlayBody)
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(52.dp),
                        style = GlassStyle.Regular.tint(Accent)
                    ) {
                        GlassText("GlassButton", style = OverlayButton, color = Color.White)
                    }
                    ModifierButton("glassButton", Modifier.weight(1f), onDismiss)
                }
            }
        }
    }
}

@Composable
private fun ModifierButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    val state = rememberGlassState()
    Box(
        modifier.height(52.dp).glassButton(onClick = onClick, state = state),
        contentAlignment = Alignment.Center
    ) {
        GlassText(label, style = OverlayButton, color = state.contentColor)
    }
}

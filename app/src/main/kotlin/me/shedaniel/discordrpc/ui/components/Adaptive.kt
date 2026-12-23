package me.shedaniel.discordrpc.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Material window width classes. */
enum class WidthClass { COMPACT, MEDIUM, EXPANDED }

@Composable
fun windowWidthClass(): WidthClass {
    val w = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return when {
        w < 600.dp -> WidthClass.COMPACT
        w < 840.dp -> WidthClass.MEDIUM
        else -> WidthClass.EXPANDED
    }
}

/**
 * Side-by-side panes (list-detail, supporting pane): expanded width and at least medium height. A phone in
 * landscape is wide but too short for two panes to be practical.
 */
@Composable
fun useTwoPanes(): Boolean {
    val size = LocalWindowInfo.current.containerSize
    val (w, h) = with(LocalDensity.current) { size.width.toDp() to size.height.toDp() }
    return w >= 840.dp && h >= 480.dp
}

/** Lists and forms: past this they stop being comfortable to read. */
val ReadableWidth = 760.dp

/** A narrower column for single-purpose flows (onboarding, Home on medium widths). */
val NarrowWidth = 600.dp

/** Fills the width up to [max], centred in whatever is left. */
fun Modifier.readableWidth(max: Dp = ReadableWidth): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max).fillMaxWidth()

package me.shedaniel.discordrpc.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import me.shedaniel.discordrpc.ui.components.WidthClass
import me.shedaniel.discordrpc.ui.components.readableWidth
import me.shedaniel.discordrpc.ui.components.windowWidthClass
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import me.shedaniel.discordrpc.R
import me.shedaniel.discordrpc.ui.nav.Tab
import me.shedaniel.discordrpc.ui.theme.rememberHaptics

private data class TabSpec(val tab: Tab, val label: Int, val icon: ImageVector, val selectedIcon: ImageVector)

private val tabs = listOf(
    TabSpec(Tab.NOW, R.string.tab_now, Icons.Outlined.Circle, Icons.Rounded.Circle),
    TabSpec(Tab.RULES, R.string.tab_rules, Icons.Outlined.Rule, Icons.Rounded.Rule),
    TabSpec(Tab.APPS, R.string.tab_apps, Icons.Outlined.Apps, Icons.Rounded.Apps),
    TabSpec(Tab.DATA, R.string.tab_data, Icons.Outlined.DataUsage, Icons.Rounded.DataUsage),
)

@Composable
fun MainScreen() {
    var tab by rememberSaveable { mutableStateOf(Tab.NOW) }
    val haptics = rememberHaptics()
    BackHandler(enabled = tab != Tab.NOW) { tab = Tab.NOW }
    val rail = windowWidthClass() != WidthClass.COMPACT
    val select: (Tab) -> Unit = { t ->
        if (t != tab) haptics.tick()
        tab = t
    }
    Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        if (rail) {
            // Tablets and unfolded phones: the destinations move to a rail so content keeps the full height.
            WideNavigationRail(
                arrangement = Arrangement.Center,
                colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                tabs.forEach { spec ->
                    val selected = tab == spec.tab
                    WideNavigationRailItem(
                        selected = selected,
                        onClick = { select(spec.tab) },
                        icon = { Icon(if (selected) spec.selectedIcon else spec.icon, contentDescription = null) },
                        label = { Text(stringResource(spec.label)) },
                        railExpanded = false,
                    )
                }
            }
        }
        // The rail already covers the start-side cutout and system bars, so nothing beside it may add them again.
        // Content only has to clear the end side.
        val sides = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.weight(1f).then(
                if (rail) Modifier.consumeWindowInsets(sides.only(WindowInsetsSides.Start)).windowInsetsPadding(sides.only(WindowInsetsSides.End))
                else Modifier,
            ),
            bottomBar = {
                if (!rail) ShortNavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    tabs.forEach { spec ->
                        val selected = tab == spec.tab
                        ShortNavigationBarItem(
                            selected = selected,
                            onClick = { select(spec.tab) },
                            icon = { Icon(if (selected) spec.selectedIcon else spec.icon, contentDescription = null) },
                            label = { Text(stringResource(spec.label)) },
                        )
                    }
                }
            },
        ) { padding ->
            TabContent(tab, rail, padding, onOpenTab = { tab = it })
        }
    }
}

@Composable
private fun TabContent(tab: Tab, rail: Boolean, padding: PaddingValues, onOpenTab: (Tab) -> Unit) {
    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fastOut = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    AnimatedContent(
        targetState = tab,
        // Slide in the direction of the destination tab: sideways next to a bottom bar, vertically next to a rail.
        transitionSpec = {
            val dir = if (targetState.ordinal > initialState.ordinal) 1 else -1
            if (rail) {
                (slideInVertically(slide) { dir * it / 8 } + fadeIn(effects)) togetherWith
                    (slideOutVertically(slide) { -dir * it / 8 } + fadeOut(fastOut))
            } else {
                (slideInHorizontally(slide) { dir * it / 5 } + fadeIn(effects)) togetherWith
                    (slideOutHorizontally(slide) { -dir * it / 5 } + fadeOut(fastOut))
            }
        },
        label = "tab",
        modifier = Modifier.fillMaxSize(),
    ) { t ->
        Box(Modifier.fillMaxSize()) {
            val bottom = PaddingValues(bottom = padding.calculateBottomPadding())
            when (t) {
                Tab.NOW -> HomeScreen(bottom, onOpenTab = onOpenTab)
                // Lists stay a comfortable width on big screens.
                Tab.RULES -> RulesScreen(bottom) // list-detail on wide screens
                Tab.APPS -> Box(Modifier.fillMaxSize().readableWidth()) { AppsScreen(bottom) }
                Tab.DATA -> Box(if (windowWidthClass() == WidthClass.EXPANDED) Modifier.fillMaxSize().padding(horizontal = 8.dp) else Modifier.fillMaxSize().readableWidth()) { DataScreen(bottom) }
            }
        }
    }
}

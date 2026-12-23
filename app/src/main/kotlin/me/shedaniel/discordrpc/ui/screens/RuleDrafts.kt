package me.shedaniel.discordrpc.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.shedaniel.discordrpc.core.rules.Rule
import me.shedaniel.discordrpc.ui.nav.Route

/**
 * Editor state that has to outlive any one pane: switching tabs, or the window crossing between one and
 * two panes (rotation, folding, resizing), must neither close the open rule nor lose unsaved edits.
 * Lives as long as the process, like the rest of the UI state that isn't persisted.
 */
object RuleDrafts {
    /** The rule open in the list-detail pane, if any. */
    var selection by mutableStateOf<Route.RuleEditor?>(null)

    /** Unsaved edits, per editor. Only present while different from what's stored. */
    val drafts = mutableStateMapOf<Route.RuleEditor, Rule>()

    fun hasUnsaved(route: Route.RuleEditor?) = route != null && route in drafts
}

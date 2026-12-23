package com.frcteam1939.scouting2026.android.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

data class BottomBarTab(val label: String, val icon: ImageVector)

const val TAB_ANIMATION_MILLIS = 220

@Composable
private fun animateTabSelection(tabs: List<BottomBarTab>, selectedIndex: Int): List<State<Float>> =
    tabs.mapIndexed { index, tab ->
        animateFloatAsState(
            targetValue = if (index == selectedIndex) 1f else 0f,
            animationSpec = tween(TAB_ANIMATION_MILLIS, easing = FastOutSlowInEasing),
            label = tab.label
        )
    }

@Composable
fun ScoutingBottomBar(
    tabs: List<BottomBarTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val selection = animateTabSelection(tabs, selectedIndex)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Layout(
            modifier = Modifier
                .widthIn(max = 472.dp)
                .fillMaxWidth()
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(
                        radius = 8.dp,
                        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f),
                        spread = (-2).dp,
                        offset = DpOffset(x = 0.dp, y = 6.dp)
                    )
                )
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                .height(64.dp)
                .padding(horizontal = 8.dp)
                .selectableGroup(),
            content = {
                Box(Modifier.background(MaterialTheme.colorScheme.primary, CircleShape))
                tabs.forEachIndexed { index, tab ->
                    ScoutingTab(
                        tab = tab,
                        selected = index == selectedIndex,
                        selection = { selection[index].value },
                        onClick = { onTabSelected(index) }
                    )
                }
            }
        ) { measurables, constraints ->
            val placeables = measurables.drop(1).map { it.measure(Constraints(maxHeight = constraints.maxHeight)) }
            val gap = (constraints.maxWidth - placeables.sumOf { it.width }) / (placeables.size + 1f)
            val tabStarts = placeables.indices.map { index ->
                gap * (index + 1) + placeables.take(index).sumOf { it.width }
            }

            val weights = selection.map { it.value }
            val totalWeight = weights.sum().coerceAtLeast(0.01f)
            val pillStart = weights.indices.sumOf { (weights[it] * tabStarts[it]).toDouble() } / totalWeight
            val pillWidth = weights.indices.sumOf { (weights[it] * placeables[it].width).toDouble() } / totalWeight
            val pill = measurables.first().measure(
                Constraints.fixed(pillWidth.roundToInt(), placeables.maxOf { it.height })
            )

            layout(constraints.maxWidth, constraints.maxHeight) {
                pill.place(pillStart.roundToInt(), (constraints.maxHeight - pill.height) / 2)
                placeables.forEachIndexed { index, tab ->
                    tab.place(tabStarts[index].roundToInt(), (constraints.maxHeight - tab.height) / 2)
                }
            }
        }
    }
}

@Composable
private fun ScoutingTab(
    tab: BottomBarTab,
    selected: Boolean,
    selection: () -> Float,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(TAB_ANIMATION_MILLIS),
        label = "tab color"
    )

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .selectable(
                selected = selected,
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { contentDescription = tab.label }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = tab.icon, contentDescription = null, tint = contentColor)
        Text(
            text = tab.label,
            color = contentColor,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .clearAndSetSemantics { }
                .graphicsLayer { alpha = selection() }
                // The label takes up more room as its tab gets selected
                .layout { measurable, constraints ->
                    val label = measurable.measure(constraints.copy(minWidth = 0))
                    val spacing = 8.dp.roundToPx()
                    val width = ((label.width + spacing) * selection()).roundToInt()
                    layout(width, label.height) { label.place(spacing, 0) }
                }
        )
    }
}

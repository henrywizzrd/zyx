package com.henrywizzrd.zyx.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** A switch in a page; popups have their own (PopSwitch). */
@Composable
fun Switch(label: String, on: Boolean, onSwitch: (Boolean) -> Unit) {
    val c = LocalColors.current
    val v = animateFloatAsState(if (on) 1f else 0f, tween(180), label = "switch")
    Box(
        Modifier.semantics { contentDescription = label }.toggleable(on, role = Role.Switch, interactionSource = null, indication = null, onValueChange = onSwitch)
            .padding(vertical = 8.dp).size(50.dp, 30.dp).background(if (on) c.accent else c.soft.copy(alpha = 0.35f), CircleShape),
    ) {
        Spacer(Modifier.padding(3.dp).size(24.dp).graphicsLayer { translationX = 20.dp.toPx() * v.value }.background(Color.White, CircleShape))
    }
}

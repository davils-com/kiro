/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.ui.components.drawer

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import com.davils.kiro.ui.components.primitive.interaction.isChord
import com.davils.kiro.ui.components.primitive.motion.spatialSpring
import com.davils.kiro.ui.components.primitive.overlay.Physical
import com.davils.kiro.ui.components.theme
import com.davils.kiro.ui.core.focus.collectIsFocusVisibleAsState
import com.davils.kiro.ui.core.focus.focusAnchor
import kotlinx.coroutines.launch

@Composable
internal fun DrawerSnapHandle(snaps: DrawerSnaps, physical: Physical, style: DrawerStyle) {
    val source = remember { MutableInteractionSource() }
    val isFocusVisible by source.collectIsFocusVisibleAsState()
    val scope = rememberCoroutineScope()
    val spring = theme.spatialSpring<Float>()
    val settle = { target: Float ->
        val _ = scope.launch { snaps.settle(target = target, spec = spring) }
    }
    val keys = Modifier.onKeyEvent { event ->
        val target = stopOf(key = event.key, snaps = snaps, physical = physical).takeUnless { event.isChord }
        target?.takeIf { event.type == KeyEventType.KeyDown }?.let(settle)
        target != null
    }
    val spoken = Modifier.semantics {
        contentDescription = style.handleLabel
        progressBarRangeInfo = ProgressBarRangeInfo(current = snaps.share, range = snaps.shares)
        setProgress { share ->
            settle(snaps.stopNear(share))
            true
        }
    }
    val focusing = Modifier.focusAnchor().focusable(interactionSource = source)
    DrawerHandle(
        isVertical = true,
        style = style,
        color = style.handleFocusColor.takeIf { isFocusVisible } ?: style.handleColor,
        modifier = keys.then(focusing).then(spoken),
    )
}

private fun stopOf(key: Key, snaps: DrawerSnaps, physical: Physical): Float? {
    val stops = mapOf(
        Key.DirectionUp to snaps.stopAfter(isTaller = physical == Physical.Bottom),
        Key.DirectionDown to snaps.stopAfter(isTaller = physical != Physical.Bottom),
        Key.MoveHome to snaps.stopNear(snaps.shares.start),
        Key.MoveEnd to snaps.stopNear(snaps.shares.endInclusive),
    )
    return stops[key]
}

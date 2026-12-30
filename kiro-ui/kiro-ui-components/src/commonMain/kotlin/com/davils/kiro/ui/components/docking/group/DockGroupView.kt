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
package com.davils.kiro.ui.components.docking.group

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.ui.components.docking.DockScene
import com.davils.kiro.ui.components.docking.drag.DropKind
import com.davils.kiro.ui.components.docking.drag.dropMark
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.panel.ViewActions
import com.davils.kiro.ui.core.focus.focusRegion

@Composable
internal fun DockGroupView(group: DockGroup, scene: DockScene) {
    val use = {
        val isUsed = scene.layout.current == group.id
        if (!isUsed) scene.state.change { layout -> layout.used(group.id) }
    }
    val root = Modifier
        .fillMaxSize()
        .onFocusChanged { state -> if (state.hasFocus) use() }
        .pointerInput(use) { awaitPointerEventScope { while (true) if (isPressed()) use() } }
        .focusRegion()
    val isTabbed = scene.window == null || scene.layout.rules.isWindowShared
    Column(modifier = root) {
        when (isTabbed) {
            true -> DockTabs(group = group, scene = scene)
            false -> group.active?.let { view -> ViewActions(view = view, scene = scene) }
        }
        val body = Modifier
            .weight(1f)
            .fillMaxWidth()
            .clipToBounds()
            .dropMark(area = scene.area, kind = DropKind.Body, id = group.id)
        Box(modifier = body) { group.active?.let { view -> scene.contents.of(view)() } }
    }
}

private suspend fun AwaitPointerEventScope.isPressed(): Boolean {
    val event = awaitPointerEvent(PointerEventPass.Initial)
    return event.type == PointerEventType.Press
}

private fun DockLayout.used(id: Int): DockLayout {
    val shown = groups.firstOrNull { group -> group.id == id }?.active
    return shown?.let { view -> open(view) } ?: this
}

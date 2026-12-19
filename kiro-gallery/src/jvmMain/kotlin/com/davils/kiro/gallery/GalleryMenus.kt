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

package com.davils.kiro.gallery

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menubar.MenubarScope

private const val DEFAULT_ZOOM: Int = 100

private val zooms: List<Int> = listOf(90, DEFAULT_ZOOM, 125)

private val texts: GalleryTexts.Menu = GalleryTexts.menu

private val idle: () -> Unit = {}

internal class GalleryMenus(private val onNewWindow: () -> Unit, private val onQuit: () -> Unit) {
    var isStatusBarVisible: Boolean by mutableStateOf(true)
        private set

    var zoom: Int by mutableIntStateOf(DEFAULT_ZOOM)
        private set

    fun describe(
        scope: MenubarScope,
        formats: Formats = Formats(Language.Root),
        onBack: () -> Unit = idle,
        onForward: () -> Unit = idle,
    ) {
        scope.menu(label = texts.file.text(formats)) { file(formats) }
        scope.menu(label = texts.edit.text(formats)) { edit(formats) }
        scope.menu(label = texts.view.text(formats)) { view(formats) }
        scope.menu(label = texts.go.text(formats)) {
            item(label = texts.back.text(formats), onClick = onBack, shortcut = "⌥←")
            item(label = texts.forward.text(formats), onClick = onForward, shortcut = "⌥→")
        }
    }

    private fun MenuScope.file(formats: Formats) {
        item(label = texts.newWindow.text(formats), onClick = onNewWindow, shortcut = "⌘N")
        item(label = texts.open.text(formats), onClick = idle, shortcut = "⌘O")
        sub(label = texts.openRecent.text(formats)) {
            item(label = "inventory.kide", onClick = idle)
            item(label = "rack-a.kide", onClick = idle)
        }
        separator()
        item(label = texts.quit.text(formats), onClick = onQuit, shortcut = "⌘Q")
    }

    private fun MenuScope.edit(formats: Formats) {
        item(label = texts.undo.text(formats), onClick = idle, shortcut = "⌘Z")
        item(label = texts.redo.text(formats), onClick = idle, shortcut = "⇧⌘Z")
        separator()
        item(label = texts.cut.text(formats), onClick = idle, shortcut = "⌘X")
        item(label = texts.copy.text(formats), onClick = idle, shortcut = "⌘C")
        item(label = texts.paste.text(formats), onClick = idle, shortcut = "⌘V")
    }

    private fun MenuScope.view(formats: Formats) {
        checkbox(
            label = texts.statusBar.text(formats),
            checked = isStatusBarVisible,
            onCheckedChange = { visible -> isStatusBarVisible = visible },
            shortcut = "⇧⌘B",
        )
        separator()
        label(text = texts.zoom.text(formats))
        zooms.forEach { percent ->
            radio(
                label = texts.percent(Decimal.of(percent.toDouble() / DEFAULT_ZOOM)).text(formats),
                value = percent,
                selected = zoom,
                onSelect = { value -> zoom = value },
            )
        }
    }
}

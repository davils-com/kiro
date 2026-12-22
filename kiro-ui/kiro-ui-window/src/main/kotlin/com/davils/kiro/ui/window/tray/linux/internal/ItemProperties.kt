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

package com.davils.kiro.ui.window.tray.linux.internal

internal object ItemProperties {
    private val signals: Map<String, String> = mapOf(
        "Title" to "NewTitle",
        "IconPixmap" to "NewIcon",
        "ToolTip" to "NewToolTip",
        "Menu" to "NewMenu",
    )

    fun of(content: TrayContent, hasMenu: Boolean): Map<String, BusValue> = mapOf(
        "Category" to BusValue.text("ApplicationStatus"),
        "Id" to BusValue.text(content.id),
        "Title" to BusValue.text(content.tooltip),
        "Status" to BusValue.text("Active"),
        "WindowId" to BusValue.number(0),
        "IconThemePath" to BusValue.text(""),
        "IconName" to BusValue.text(""),
        "IconPixmap" to BusValue.pixmaps(content.pixmaps),
        "OverlayIconName" to BusValue.text(""),
        "OverlayIconPixmap" to BusValue.pixmaps(emptyList()),
        "AttentionIconName" to BusValue.text(""),
        "AttentionIconPixmap" to BusValue.pixmaps(emptyList()),
        "AttentionMovieName" to BusValue.text(""),
        "ToolTip" to BusValue.toolTip(content.tooltip),
        "ItemIsMenu" to BusValue.truth(false),
        "Menu" to BusValue.path(BusNames.MENU_PATH.takeIf { hasMenu } ?: BusNames.NO_MENU_PATH),
    )

    fun signalsOf(previous: Map<String, BusValue>, next: Map<String, BusValue>): List<String> {
        val changed = signals.filterKeys { name -> previous[name] != next[name] }
        return changed.values.toList()
    }
}

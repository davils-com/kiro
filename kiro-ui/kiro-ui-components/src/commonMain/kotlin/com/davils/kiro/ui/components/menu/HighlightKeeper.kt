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

package com.davils.kiro.ui.components.menu

internal class HighlightKeeper(private val controller: MenuController) {
    private var subject: Any? = null
    private var isPlaced: Boolean = false

    fun follow(entries: List<MenuEntry.Interactive>, subject: Any, start: Int?) {
        controller.bind(entries)
        val isSettled = isPlaced || start == null || controller.highlighted != null
        if (isSettled && subject == this.subject) return
        this.subject = subject
        isPlaced = start != null
        controller.highlighted = start
    }
}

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

package com.davils.kiro.gallery.demo.mail

import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.shortcut.edit.EditActions
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal fun NavigationBuilder.editorMenu() {
    val wrapped = MutableStateFlow(true)
    val saved: StateFlow<Boolean> = MutableStateFlow(false)
    val recent = MutableStateFlow(listOf("Report", "Notes"))
    menu(EditorMenu) {
        group(label = "File") {
            action(id = "file.save", label = "Save", isEnabled = { _ -> saved.asLiveValue() }) { _ -> }
            group(label = "Open recent") {
                entries({ _ -> recent.asLiveValue() }) { name ->
                    action(id = "file.recent", label = name) { _ ->
                        val others = recent.value - name
                        recent.value = listOf(name) + others
                    }
                }
            }
        }
        group(label = "Edit") {
            command(EditActions.Undo)
            command(EditActions.Redo)
            separator()
            command(EditActions.Cut)
            command(EditActions.Copy)
            command(EditActions.Paste)
            command(EditActions.SelectAll)
        }
        group(label = "View") {
            toggle(id = "view.wrap", label = "Wrap lines", isOn = { _ -> wrapped.asLiveValue() }) { _, isOn ->
                wrapped.value = isOn
            }
        }
    }
}

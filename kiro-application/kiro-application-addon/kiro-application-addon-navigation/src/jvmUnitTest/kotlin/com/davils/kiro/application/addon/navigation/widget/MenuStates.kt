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

package com.davils.kiro.application.addon.navigation.widget

import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.action.shortcutAction
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.CopyOnWriteArrayList

internal class MenuStates {
    val wrapped: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val saved: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val named: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val recent: MutableStateFlow<List<String>> = MutableStateFlow(listOf(REPORT))
    val log: MutableList<String> = CopyOnWriteArrayList()

    private val wrappedNow: LiveValue<Boolean> = wrapped.asLiveValue()
    private val namedNow: LiveValue<Boolean> = named.asLiveValue()

    val navigation: NavigationBuilder.() -> Unit = {
        windows(MainWindow)
        destinations(Home)
        menu(Primary) {
            group(label = VIEW) {
                action(id = "app.save", label = SAVE, isEnabled = { _ -> saved.asLiveValue() }) { _ -> log += SAVE }
                toggle(id = "app.wrap", label = WRAP, isOn = { _ -> wrappedNow }) { _, isOn -> wrapped.value = isOn }
                choice(id = "app.name", label = BY_NAME, isSelected = { _ -> namedNow }) { _ -> log += BY_NAME }
                command(Print)
                command(Export)
                entries({ _ -> recent.asLiveValue() }) { name ->
                    action(id = "app.recent", label = name) { _ -> log += name }
                }
            }
        }
    }

    companion object {
        const val VIEW: String = "View"
        const val WRAP: String = "Wrap"
        const val SAVE: String = "Save"
        const val PRINT: String = "Print"
        const val EXPORT: String = "Export"
        const val BY_NAME: String = "By name"
        const val REPORT: String = "Report"
        val Print: ShortcutAction = shortcutAction(id = "app.print", title = PRINT)
        val Export: ShortcutAction = shortcutAction(id = "app.export", title = EXPORT)
    }
}

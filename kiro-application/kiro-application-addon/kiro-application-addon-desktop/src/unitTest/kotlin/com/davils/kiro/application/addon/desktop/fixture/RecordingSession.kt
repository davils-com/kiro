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

package com.davils.kiro.application.addon.desktop.fixture

import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.core.Application
import java.util.concurrent.CopyOnWriteArrayList

internal class RecordingSession(override val application: Application) : DesktopSession {
    val calls: MutableList<String> = CopyOnWriteArrayList()

    val launched: MutableList<suspend DesktopSession.() -> Unit> = CopyOnWriteArrayList()

    override val router: Router get() = error("The tray asks for no router")

    suspend fun carryOut() {
        val actions = launched.toList()
        launched.clear()
        actions.forEach { action -> action() }
    }

    override fun show() {
        calls += "show"
    }

    override fun quit() {
        calls += "quit"
    }

    override fun launch(action: suspend DesktopSession.() -> Unit) {
        calls += "launch"
        launched += action
    }
}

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

import com.davils.kiro.application.addon.desktop.splash.SplashContext
import com.davils.kiro.application.core.controller.Controller
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

internal class StartController(val context: SplashContext) : Controller<Int>(initial = 0) {
    init {
        val _ = context.scope.launch {
            val steps = context.start.map { start -> start.splash.steps.size }
            steps.collect { size -> update { _ -> size } }
        }
    }

    fun close() {
        context.start.value.onClose()
    }
}

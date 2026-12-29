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
import com.davils.kiro.application.core.controller.StatefulController

internal class StartController(val context: SplashContext) : StatefulController<StepCount>(initial = StepCount()) {
    override suspend fun onStart() {
        observe(context.start) { _, start -> StepCount(start.splash.steps.size) }
    }

    fun close() {
        context.start.value.onClose()
    }
}

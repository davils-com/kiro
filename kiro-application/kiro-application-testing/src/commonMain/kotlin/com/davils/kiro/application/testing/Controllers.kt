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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.testing

import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.core.controller.ControllerLifetime
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Starts [controller] as a page would, runs [block] with it and stops it, also when [block] fails.
 *
 * A failure of the start, of launched work or of the stop would only be reported in an application. Here it fails the
 * test, after [block] and the stop, so that no test passes by accident.
 *
 * ```kotlin
 * runController(LanguageController(watchSpeech, chooseLanguage)) { controller ->
 *     controller.speak("de")
 *     controller.state.first { state -> state.speech.language.value == "de" }
 * }
 * ```
 *
 * @param C the class of the controller.
 * @param controller the controller, which nobody started before.
 * @param context what the work of the controller runs with besides the context of the caller, such as another
 *   dispatcher for a test that blocks its own.
 * @param block the test.
 * @throws Throwable what [block] threw, else the first failure of the controller.
 * @since 1.0.0
 */
public suspend fun <C : Controller> runController(
    controller: C,
    context: CoroutineContext = EmptyCoroutineContext,
    block: suspend (controller: C) -> Unit,
) {
    val failures = MutableStateFlow(emptyList<Throwable>())
    val scope = CoroutineScope(currentCoroutineContext() + context)
    val lifetime = ControllerLifetime(controller = controller, scope = scope) { cause ->
        failures.update { found -> found + cause }
    }
    lifetime.start()
    try {
        block(controller)
    } finally {
        withContext(NonCancellable) { lifetime.stop() }
    }
    failures.value.firstOrNull()?.let { cause -> throw cause }
}

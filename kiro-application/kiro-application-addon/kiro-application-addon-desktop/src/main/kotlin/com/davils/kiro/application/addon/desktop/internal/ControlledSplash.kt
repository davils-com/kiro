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

package com.davils.kiro.application.addon.desktop.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.davils.kiro.application.addon.desktop.splash.SplashContext
import com.davils.kiro.application.addon.desktop.splash.SplashStart
import com.davils.kiro.application.addon.navigation.ui.LocalApplication
import com.davils.kiro.application.core.controller.Controller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Composable
internal fun <C : Controller> ControlledSplash(
    start: SplashStart,
    factory: (SplashContext) -> C,
    content: @Composable (C) -> Unit,
) {
    val application = LocalApplication.current
    val scope = rememberCoroutineScope()
    val starts = remember { MutableStateFlow(start) }
    val owned = remember {
        val created = SplashController(
            controller = factory(SplashContextImpl(starts.asStateFlow())),
            composition = scope,
            calls = application?.let(::Calls),
        )
        created.also(SplashController<C>::start)
    }
    SideEffect { starts.value = start }
    content(owned.controller)
}

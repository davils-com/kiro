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

package com.davils.kiro.application.addon.shortcut.bench

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.application.addon.shortcut.ShortcutsBuilder
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHost
import com.davils.kiro.application.addon.shortcut.keymap
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

internal val still: Theme = Theme.light().let { theme ->
    theme.copy(
        motion = theme.motion.copy(isReduced = true),
    )
}

@OptIn(ExperimentalTestApi::class)
internal class Bench(val keymap: Keymap, private val test: ComposeUiTest, val log: MutableList<String>) :
    ComposeUiTest by test {
    fun show(content: @Composable ColumnScope.() -> Unit) {
        setContent {
            ThemeProvider(theme = still) {
                ShortcutHost(keymap) { Column(content = content) }
            }
        }
        waitForIdle()
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun bench(
    describe: ShortcutsBuilder.(MutableList<String>) -> Unit = {},
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
    block: Bench.() -> Unit,
) {
    runComposeUiTest {
        val log = mutableListOf<String>()
        val keymap = keymap(CoroutineScope(dispatcher)) { describe(log) }
        Bench(keymap = keymap, test = this, log = log).block()
    }
}

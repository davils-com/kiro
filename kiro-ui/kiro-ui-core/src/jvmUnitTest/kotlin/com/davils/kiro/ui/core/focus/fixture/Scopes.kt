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

package com.davils.kiro.ui.core.focus.fixture

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onKeyEvent
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.core.focus.FocusScopeState
import com.davils.kiro.ui.core.focus.focusScope

@Composable
internal fun Scoped(
    state: FocusScopeState,
    isEnabled: Boolean = true,
    onKey: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    ThemeProvider(theme = Theme.light()) {
        val keys = Modifier.onKeyEvent { _ ->
            onKey()
            false
        }
        Column(modifier = keys.focusScope(state, isEnabled = isEnabled, isEntered = true), content = content)
    }
}

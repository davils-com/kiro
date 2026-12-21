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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.environment.EnvironmentVariable
import com.davils.kiro.ui.code.environment.EnvironmentVariables
import com.davils.kiro.ui.code.environment.rememberEnvironmentVisibility

@Composable
internal fun EnvironmentVariablesShownDemo() {
    EnvironmentVariables(
        variables = listOf(
            EnvironmentVariable(name = "APP_ENV", value = "staging"),
            EnvironmentVariable(name = "PORT", value = "8080"),
            EnvironmentVariable(name = "FEATURE_FLAGS", value = "editor-v2,terminal-follow"),
        ),
        modifier = Modifier.width(520.dp),
        title = "Staging",
        visibility = rememberEnvironmentVisibility(isAllInitiallyShown = true),
    )
}

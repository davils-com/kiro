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
package com.davils.kiro.ui.components.docking.fixture

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun Counter(name: String) {
    var saved by rememberSaveable { mutableIntStateOf(0) }
    var held by remember { mutableIntStateOf(0) }
    Column {
        Button(
            onClick = {
                saved++
                held++
            },
            modifier = Modifier.testTag("count $name"),
        ) { Text("Count $name") }
        Text("$name saved $saved held $held")
    }
}

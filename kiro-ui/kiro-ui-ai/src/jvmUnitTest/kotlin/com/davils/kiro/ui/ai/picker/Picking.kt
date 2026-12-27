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
package com.davils.kiro.ui.ai.picker

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.modelselector.ModelOption
import com.davils.kiro.ui.ai.modelselector.ModelSelector

@OptIn(ExperimentalTestApi::class)
internal class Picking(models: List<ModelOption>) {
    var models: List<ModelOption> by mutableStateOf(models)
    val picked: MutableList<String> = mutableListOf()

    fun showIn(test: ComposeUiTest) {
        test.setContent {
            Themed {
                ModelSelector(
                    open = true,
                    onOpenChange = {},
                    models = models,
                    selected = null,
                    onSelect = { model -> picked += model.id },
                )
            }
        }
    }
}

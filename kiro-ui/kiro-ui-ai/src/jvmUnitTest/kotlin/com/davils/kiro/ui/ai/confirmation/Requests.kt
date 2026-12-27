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
package com.davils.kiro.ui.ai.confirmation

import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kiro.ui.ai.fixture.Themed

@OptIn(ExperimentalTestApi::class)
internal class Requests(requests: List<String>) {
    val waiting: SnapshotStateList<String> = requests.toMutableStateList()
    val decided: MutableList<String> = mutableListOf()

    fun showIn(test: ComposeUiTest, onDecided: () -> Unit = { waiting.removeAt(0) }) {
        test.setContent {
            Themed {
                waiting.firstOrNull()?.let { request ->
                    Confirmation(
                        request = request,
                        decision = null,
                        onDecide = { decision ->
                            decided += "$decision: $request"
                            onDecided()
                        },
                    )
                }
            }
        }
    }
}

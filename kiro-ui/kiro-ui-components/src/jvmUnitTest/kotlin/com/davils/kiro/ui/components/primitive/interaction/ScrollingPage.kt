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

package com.davils.kiro.ui.components.primitive.interaction

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed

internal class ScrollingPage(val content: @Composable (Modifier, (Any) -> Unit) -> Unit, isScrolling: Boolean = true) {
    val scroll: ScrollState = ScrollState(initial = 0)
    val changes: MutableList<Any> = mutableListOf()
    private val scrolling: Modifier = Modifier.takeIf { !isScrolling } ?: Modifier.verticalScroll(scroll)

    @Composable
    fun Show() {
        Themed {
            Box(modifier = Modifier.size(300.dp).then(scrolling)) {
                Column(modifier = Modifier.width(200.dp)) {
                    Spacer(modifier = Modifier.height(100.dp))
                    content(Modifier.testTag(TAG)) { change -> changes += change }
                    Spacer(modifier = Modifier.height(1000.dp))
                }
            }
        }
    }
}

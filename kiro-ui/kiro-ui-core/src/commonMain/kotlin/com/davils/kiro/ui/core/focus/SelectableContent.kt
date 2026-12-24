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

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import com.davils.kore.core.annotation.DavilsInternal

/**
 * Lets a person select and copy the texts in it with a pointer.
 *
 * It is the [SelectionContainer] of Compose without its stop of the Tab key, which takes the focus and shows nothing of
 * it. What lies in it keeps the stops it has.
 *
 * @param modifier the modifier of the place of the texts.
 * @param content the texts.
 * @since 1.0.0
 */
@DavilsInternal
@Composable
public fun SelectableContent(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val modality = LocalInputModality.current
    val pointed = remember(modality) { Modifier.focusProperties { canFocus = isPointed(modality) } }
    SelectionContainer(modifier = modifier.then(pointed), content = content)
}

private fun isPointed(modality: InputModality?): Boolean =
    Snapshot.withoutReadObservation { modality?.isKeyboard != true }

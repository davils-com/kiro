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
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockSize
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.codeblock.codeBlockStyle

private const val COMMAND: String = "./gradlew :kiro-gallery:run"

@Composable
internal fun CodeBlockCommandDemo() {
    val style = codeBlockStyle(variant = CodeBlockVariant.Default, size = CodeBlockSize.Sm)
    CodeBlock(
        modifier = Modifier.width(360.dp),
        size = CodeBlockSize.Sm,
        actions = { CodeBlockCopyButton(value = COMMAND) },
        style = style.copy(areActionsAlwaysShown = true),
    ) {
        CodeBlockContent(code = COMMAND)
    }
}

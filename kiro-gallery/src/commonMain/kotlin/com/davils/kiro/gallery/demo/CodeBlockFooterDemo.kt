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
import com.davils.kiro.ui.components.codeblock.CodeBlockActions
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.codeblock.CodeBlockCopyButton
import com.davils.kiro.ui.components.codeblock.CodeBlockFooter
import com.davils.kiro.ui.components.codeblock.CodeBlockHeader
import com.davils.kiro.ui.components.codeblock.CodeBlockTitle
import com.davils.kiro.ui.components.codeblock.CodeBlockVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Terminal

private val output: String = listOf(
    "> Task :kiro-gallery:compileKotlinJvm FAILED",
    "e: CardDemo.kt:42:9 Unresolved reference 'CardFoter'.",
).joinToString(separator = "\n")

@Composable
internal fun CodeBlockFooterDemo() {
    CodeBlock(modifier = Modifier.width(420.dp), variant = CodeBlockVariant.Destructive) {
        CodeBlockHeader {
            CodeBlockTitle(text = "Build output", icon = Lucide.Terminal)
            CodeBlockActions { CodeBlockCopyButton(value = output) }
        }
        CodeBlockContent(code = output, isWrapped = true)
        CodeBlockFooter { Text("Exit code 1 after 12 seconds") }
    }
}

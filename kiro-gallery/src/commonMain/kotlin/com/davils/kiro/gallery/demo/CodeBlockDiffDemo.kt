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
import com.davils.kiro.ui.components.codeblock.CodeBlockHeader
import com.davils.kiro.ui.components.codeblock.CodeBlockTitle
import com.davils.kiro.ui.components.codeblock.CodeLineVariant

private val code: String = listOf(
    "interface GigabitEthernet1/0/1",
    " description uplink to core-01",
    " switchport access vlan 10",
    " switchport access vlan 20",
    " spanning-tree portfast",
).joinToString(separator = "\n")

private val changes: Map<Int, CodeLineVariant> = mapOf(
    14 to CodeLineVariant.Removed,
    15 to CodeLineVariant.Added,
)

@Composable
internal fun CodeBlockDiffDemo() {
    CodeBlock(modifier = Modifier.width(420.dp)) {
        CodeBlockHeader { CodeBlockTitle(text = "core-01.cfg") }
        CodeBlockContent(code = code, isLineNumbered = true, startLine = 12, lineVariants = changes)
    }
}

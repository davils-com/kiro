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

package com.davils.kiro.ui.code.copy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.codeblock.CodeBlockStyle
import com.davils.kiro.ui.components.copyfield.secretCopies
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.content.transferContent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration

@Composable
internal fun CodeCopyButton(style: CodeBlockStyle, secretDuration: Duration? = null, text: () -> String) {
    val clipboard = LocalTransferClipboard.current
    val scope = rememberCoroutineScope()
    var isCopied by remember { mutableStateOf(false) }
    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(style.copiedDuration)
            isCopied = false
        }
    }
    val label = style.copiedLabel.takeIf { isCopied } ?: style.copyLabel
    Button(
        onClick = {
            val content = transferContent { text(text()) }
            scope.launch {
                val written = secretDuration?.let { duration ->
                    secretCopies.write(clipboard = clipboard, content = content, duration = duration)
                }
                isCopied = (written ?: clipboard.write(content)).isSuccess
            }
        },
        modifier = Modifier.semantics { contentDescription = label },
        variant = ButtonVariant.Ghost,
        size = ButtonSize.IconXs,
    ) {
        Icon(icon = style.copiedIcon.takeIf { isCopied } ?: style.copyIcon, placement = IconPlacement.Inline)
    }
}

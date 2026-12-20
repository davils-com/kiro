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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.transfer.clipboard.ClipboardFailure
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.clipboard.hold
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kore.core.outcome.fold
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@Composable
internal fun ClipboardDemo() {
    val clipboard = LocalTransferClipboard.current
    val scope: CoroutineScope = rememberCoroutineScope()
    var text by remember { mutableStateOf("Copied from Kiro") }
    var shown by remember { mutableStateOf("Copy something here or in another program.") }
    Column(modifier = Modifier.width(420.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Input(value = text, onValueChange = { typed -> text = typed }, placeholder = "Text to copy")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val _ = scope.launch {
                        val written = clipboard.write(transferContent { text(text) })
                        shown = written.fold(onSuccess = { "Copied" }, onFailure = ClipboardFailure::name)
                    }
                },
            ) { Text("Copy") }
            Button(
                onClick = {
                    val _ = scope.launch {
                        shown = "Held for five seconds"
                        val held = clipboard.hold(content = transferContent { text(text) }, duration = 5.seconds)
                        shown = held.fold(onSuccess = { "Gone again" }, onFailure = ClipboardFailure::name)
                    }
                },
                variant = ButtonVariant.Outline,
            ) { Text("Copy as a secret") }
            Button(
                onClick = {
                    val _ = scope.launch {
                        shown = clipboard.read().fold(onSuccess = ::described, onFailure = ClipboardFailure::name)
                    }
                },
                variant = ButtonVariant.Outline,
            ) { Text("Paste") }
        }
        Text(shown)
    }
}

private fun described(content: TransferContent?): String {
    val files = content?.files.orEmpty()
    val parts = listOfNotNull(
        content?.text?.let { text -> "Text of ${text.length} characters" },
        content?.image?.let { image -> "Image of ${image.width} × ${image.height}" },
        files.joinToString { file -> file.name }.ifEmpty { null },
    )
    return parts.joinToString().ifEmpty { "The clipboard is empty" }
}

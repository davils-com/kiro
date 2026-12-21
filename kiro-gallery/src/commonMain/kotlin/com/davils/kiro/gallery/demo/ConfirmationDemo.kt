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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.confirmation.Confirmation
import com.davils.kiro.ui.ai.confirmation.Decision
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.codeblock.CodeBlock
import com.davils.kiro.ui.components.codeblock.CodeBlockContent
import com.davils.kiro.ui.components.text.Text

@Composable
internal fun ConfirmationDemo() {
    var decision by remember { mutableStateOf<Decision?>(null) }
    Column(modifier = Modifier.width(460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Confirmation(
            request = "The assistant wants to delete 12 branches that were merged more than 90 days ago.",
            decision = decision,
            onDecide = { made -> decision = made },
            details = {
                CodeBlock { CodeBlockContent(code = "git branch --merged main | xargs git branch -d") }
            },
        )
        if (decision != null) {
            Button(onClick = { decision = null }, variant = ButtonVariant.Ghost, size = ButtonSize.Sm) {
                Text("Ask again")
            }
        }
    }
}

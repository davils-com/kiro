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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.ui.code.primitive.ToneBadge
import com.davils.kiro.ui.code.primitive.neutralTone
import com.davils.kiro.ui.code.texts.CodeTexts
import com.davils.kiro.ui.components.badge.BadgeStyle
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.StatusColor
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun SandboxStatusBadge(
    status: SandboxStatus,
    badge: BadgeStyle,
    tone: (SandboxStatus) -> StatusColor,
    label: (SandboxStatus) -> String,
    modifier: Modifier = Modifier,
) {
    ToneBadge(text = label(status), tone = tone(status), style = badge, modifier = modifier)
}

internal fun statusToneOf(status: SandboxStatus, theme: Theme): StatusColor {
    val tones = theme.colors.status
    return when (status) {
        SandboxStatus.Pending -> theme.neutralTone()
        SandboxStatus.Running -> tones.info
        SandboxStatus.Completed -> tones.success
        SandboxStatus.Failed -> tones.critical
    }
}

internal fun statusLabelOf(status: SandboxStatus, theme: Theme): String {
    val texts = CodeTexts.sandbox
    val message = when (status) {
        SandboxStatus.Pending -> texts.pending
        SandboxStatus.Running -> texts.running
        SandboxStatus.Completed -> texts.completed
        SandboxStatus.Failed -> texts.failed
    }
    return message.text(theme.formats)
}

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

package com.davils.kiro.ui.web.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyContent
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyStyle
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.empty.emptyStyle
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.web.texts.WebTexts
import com.davils.kiro.ui.web.theme

private val final: Set<WebFailureReason> = setOf(
    WebFailureReason.EngineMissing,
    WebFailureReason.NativeAccessDenied,
    WebFailureReason.Unsupported,
    WebFailureReason.NotAllowed,
    WebFailureReason.TooLarge,
)

/**
 * Says why a page cannot be shown and offers to try again where that can help. It scrolls where it has little room.
 *
 * @param failure why there is no page.
 * @param onRetry tries again.
 * @param modifier the modifier of the view.
 * @param icon the icon above the words.
 * @param style the look of the view.
 * @since 1.0.0
 */
@Composable
public fun WebFailureView(
    failure: WebFailure,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    icon: IconGraphic = webViewStyle().failureIcon,
    style: EmptyStyle = emptyStyle(),
) {
    val texts = WebTexts.failure
    val formats = theme.formats
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ScrollArea {
            Empty(style = style) {
                EmptyHeader {
                    EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = icon, contentDescription = null) }
                    EmptyTitle(texts.title.text(formats))
                    EmptyDescription(reasonOf(failure).text(formats))
                }
                if (failure.reason !in final) {
                    EmptyContent {
                        Button(onClick = onRetry, variant = ButtonVariant.Outline) { Text(texts.retry.text(formats)) }
                    }
                }
            }
        }
    }
}

private fun reasonOf(failure: WebFailure): Message {
    val texts = WebTexts.failure
    return when (failure.reason) {
        WebFailureReason.NotAllowed -> texts.notAllowed

        WebFailureReason.NotTrusted -> texts.notTrusted

        WebFailureReason.Crashed -> texts.crashed

        WebFailureReason.TooLarge -> texts.tooLarge

        WebFailureReason.EngineMissing,
        WebFailureReason.NativeAccessDenied,
        WebFailureReason.Unsupported,
        -> texts.engineMissing

        WebFailureReason.NotLoaded,
        WebFailureReason.TimedOut,
        WebFailureReason.ScriptFailed,
        WebFailureReason.Closed,
        -> texts.notLoaded
    }
}

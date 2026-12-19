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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.InlineScope
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.IconGraphic
import kotlinx.coroutines.launch

/**
 * A button that goes back in the stack of [pages] through `PageRouter.back`, enabled while the stack has an entry to
 * go back to.
 *
 * @param pages the page router.
 * @param modifier the modifier of the button.
 * @param contentDescription the text that describes the button to assistive technologies.
 * @param style the look of the button.
 * @param icon the content of the button; the back icon of [style] by default, mirrored in a right-to-left layout.
 * @since 1.0.0
 */
@Composable
public fun BackButton(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    contentDescription: String = NavigationTexts.history.back.text(),
    style: HistoryButtonStyle = historyButtonStyle(),
    icon: @Composable InlineScope.() -> Unit = {
        Icon(icon = style.directed(isForward = false), placement = IconPlacement.Inline)
    },
) {
    val stack by pages.stack.collectAsState()
    val scope = rememberCoroutineScope()
    Button(
        onClick = { scope.launch { val _ = pages.back() } },
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        enabled = stack.hasBack,
        style = style.button,
        content = icon,
    )
}

/**
 * A button that goes forward again in the history of [pages] through `PageRouter.forward`, enabled while there is a
 * route to go forward to.
 *
 * @param pages the page router.
 * @param modifier the modifier of the button.
 * @param contentDescription the text that describes the button to assistive technologies.
 * @param style the look of the button.
 * @param icon the content of the button; the forward icon of [style] by default, mirrored in a right-to-left layout.
 * @since 1.0.0
 */
@Composable
public fun ForwardButton(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    contentDescription: String = NavigationTexts.history.forward.text(),
    style: HistoryButtonStyle = historyButtonStyle(),
    icon: @Composable InlineScope.() -> Unit = {
        Icon(icon = style.directed(isForward = true), placement = IconPlacement.Inline)
    },
) {
    val stack by pages.stack.collectAsState()
    val scope = rememberCoroutineScope()
    Button(
        onClick = { scope.launch { val _ = pages.forward() } },
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        enabled = stack.hasForward,
        style = style.button,
        content = icon,
    )
}

@Composable
private fun HistoryButtonStyle.directed(isForward: Boolean): IconGraphic {
    val isReversed = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isForwardIcon = isForward != isReversed
    return forwardIcon.takeIf { isForwardIcon } ?: backIcon
}

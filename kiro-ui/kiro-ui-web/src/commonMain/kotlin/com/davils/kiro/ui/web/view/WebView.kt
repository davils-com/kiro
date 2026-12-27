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

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.page.WebDialog
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.ui.components.primitive.surface.surface
import com.davils.kiro.ui.components.progress.Progress
import com.davils.kiro.ui.core.layer.LocalOpenLayers
import com.davils.kiro.ui.web.surface.internal.PageLook
import com.davils.kiro.ui.web.surface.internal.PageSurface
import com.davils.kiro.ui.web.surface.internal.canDrawOver
import com.davils.kiro.ui.web.texts.WebTexts
import com.davils.kiro.ui.web.theme

/**
 * Shows the page of a [WebViewState] with the web engine of the system: WebKit on macOS, WebView2 on Windows, WebKitGTK
 * on Linux and an element of the document in a browser. CSS and JavaScript work as in the browser of the system.
 *
 * Give it a size, for a page has none of its own. The page is the work of the system and lies in the window beside what
 * the application draws. Where [isLayered][com.davils.kiro.platform.web.engine.WebCapabilities.isLayered] is true and
 * the application prepared for it, menus, dialogs and other content can lie over the page; elsewhere the page lies on
 * top of everything, so it steps back while a dialog, a sheet or a menu of Kiro is open in its window. Set [isCovered]
 * while something else should be seen over it, such as a toast or a layer of your own. The page is not part of a
 * picture of the application, does not follow [graphicsLayer][androidx.compose.ui.graphics.graphicsLayer] and cannot be
 * dimmed.
 *
 * Tab goes into the page, through it and out again. While the page has the keyboard, its keys are its own, and
 * only a shortcut that comes before everything else runs in the application. While it asks something and while
 * something lies over it, it has no keyboard and gets it back afterwards. A layer of your own that takes the focus
 * needs [isCovered] for that: on macOS the page would otherwise go on reading what is typed.
 *
 * A [state] can be shown in two places for a moment, such as while one content fades into another. The page is where it
 * came last, and goes back when that place goes.
 *
 * @param state the page.
 * @param modifier the modifier of the view.
 * @param label the name a screen reader says for the view, or `null` for the title of the page.
 * @param isCovered whether the page steps back and gives up the keyboard, because something lies over it. It goes on
 *   meanwhile.
 * @param style the look around the page.
 * @param dialog shows what the page asks. Whatever it is, it has to answer the dialog.
 * @param failure shows why there is no page.
 * @since 1.0.0
 */
@Composable
public fun WebView(
    state: WebViewState,
    modifier: Modifier = Modifier,
    label: String? = null,
    isCovered: Boolean = false,
    style: WebViewStyle = webViewStyle(),
    dialog: @Composable (WebDialog) -> Unit = { asked -> WebDialogView(dialog = asked) },
    failure: @Composable BoxScope.(WebFailure) -> Unit = { problem ->
        WebFailureView(failure = problem, onRetry = state::reload, icon = style.failureIcon)
    },
) {
    val page = state.page
    val isLayered = state.capabilities.isLayered && canDrawOver(state.opened)
    val source = remember { MutableInteractionSource() }
    val isFocused by source.collectIsFocusedAsState()
    val border = style.focusBorder.takeIf { isFocused } ?: style.border
    val edge = maxOf(a = style.border?.width ?: 0.dp, b = style.focusBorder.width)
    val shape = style.shape.takeIf { isLayered } ?: RectangleShape
    val name = label ?: page.title.ifEmpty { WebTexts.page.label.text(theme.formats) }
    Box(modifier = modifier.semantics { contentDescription = name }.surface(shape, style.container, border)) {
        val inside = Modifier.fillMaxSize().padding(edge).clip(shape)
        state.opened?.let { opened ->
            val look = PageLook(
                name = name,
                isLayered = isLayered,
                isFailed = page.failure != null,
                isCovered = isCovered || page.dialog != null || LocalOpenLayers.current?.isCovered == true,
                places = state.places,
                source = source,
            )
            PageSurface(page = opened, look = look, modifier = inside)
        }
        page.failure?.let { problem -> failure(problem) }
        if (page.isLoading && isLayered) {
            Box(modifier = inside, contentAlignment = Alignment.TopCenter) {
                Progress(value = page.progress, modifier = Modifier.fillMaxWidth(), style = style.progress)
            }
        }
    }
    page.dialog?.let { asked -> dialog(asked) }
}

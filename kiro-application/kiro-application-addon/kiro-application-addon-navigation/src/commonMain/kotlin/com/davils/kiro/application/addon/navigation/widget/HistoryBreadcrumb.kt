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
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.route.Presentation
import com.davils.kiro.application.addon.navigation.stack.Entry
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.application.addon.navigation.texts.NavigationTexts
import com.davils.kiro.ui.components.breadcrumb.Breadcrumb
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbEllipsis
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbItem
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbLink
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbPage
import com.davils.kiro.ui.components.breadcrumb.BreadcrumbSeparator
import com.davils.kiro.ui.core.translation.text
import kotlinx.coroutines.launch

/**
 * Shows the page entries of the stack of [pages] as a `Breadcrumb`, each by its live title: the top entry as the
 * current page and every entry below it as a link that goes back to it through `PageRouter.backTo`, with the leave
 * guards of the entries above. When the stack holds more pages than [HistoryBreadcrumbStyle.maxItems], the pages
 * between the first and the last ones fold into an ellipsis whose menu lists them. While a reactive redirect holds the
 * window, it shows only the page of the redirect and the pages above it, never those under a lock page.
 *
 * @param pages the page router.
 * @param modifier the modifier of the breadcrumb.
 * @param ellipsisDescription the text that describes the folded pages to assistive technologies.
 * @param style the look of the breadcrumb.
 * @since 1.0.0
 */
@Composable
public fun HistoryBreadcrumb(
    pages: PageRouter,
    modifier: Modifier = Modifier,
    ellipsisDescription: String = NavigationTexts.history.earlier.text(),
    style: HistoryBreadcrumbStyle = historyBreadcrumbStyle(),
) {
    val stack by pages.stack.collectAsState()
    val hold by pages.hold.collectAsState()
    val scope = rememberCoroutineScope()
    val shown = hold?.shown(stack.entries) ?: stack.entries
    val entries = shown.filter { entry -> entry.destination.presentation == Presentation.Page }
    val limit = maxOf(a = style.maxItems, b = 2)
    val isFolded = entries.size > limit
    val tail = entries.takeLast(limit - 1).takeIf { isFolded } ?: entries.drop(1)
    val folded = entries.drop(1).dropLast(tail.size)
    val titles = folded.associate { entry -> entry.id to entry.title.value.text() }
    val back = { entry: Entry -> scope.launch { val _ = pages.backTo(entry.id) } }
    val first = entries.firstOrNull() ?: return
    Breadcrumb(modifier = modifier, style = style.breadcrumb) {
        Step(entry = first, isCurrent = tail.isEmpty(), style = style, onBack = { val _ = back(first) })
        if (folded.isNotEmpty()) {
            BreadcrumbSeparator(style = style.breadcrumb)
            BreadcrumbItem(style = style.breadcrumb) {
                BreadcrumbEllipsis(contentDescription = ellipsisDescription, style = style.breadcrumb) {
                    folded.forEach { entry ->
                        item(label = titles.getValue(entry.id), onClick = { val _ = back(entry) })
                    }
                }
            }
        }
        tail.forEach { entry ->
            key(entry.id) {
                BreadcrumbSeparator(style = style.breadcrumb)
                Step(entry = entry, isCurrent = entry === tail.last(), style = style, onBack = { val _ = back(entry) })
            }
        }
    }
}

@Composable
private fun Step(entry: Entry, isCurrent: Boolean, style: HistoryBreadcrumbStyle, onBack: () -> Unit) {
    val title by entry.title.collectAsState()
    val text = title.text()
    BreadcrumbItem(style = style.breadcrumb) {
        if (isCurrent) BreadcrumbPage(text = text, style = style.breadcrumb)
        if (!isCurrent) BreadcrumbLink(text = text, onClick = onBack, style = style.breadcrumb)
    }
}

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

package com.davils.kiro.gallery.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.davils.kiro.application.addon.navigation.stack.PageRouter
import com.davils.kiro.gallery.demo.demos
import com.davils.kiro.gallery.navigation.openDemo
import com.davils.kiro.gallery.texts.GalleryTexts
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import kotlinx.coroutines.launch

private const val SEPARATOR: String = " · "

@Composable
internal fun OverviewScreen(pages: PageRouter) {
    val scope = rememberCoroutineScope()
    val byCategory = demos.groupBy { demo -> demo.category }
    val typography = theme.typography
    val title = TextStyle(
        fontFamily = typography.families.heading,
        fontSize = typography.scale.xl3.fontSize,
        fontWeight = FontWeight.SemiBold,
    )
    val heading = TextStyle(
        fontFamily = typography.families.heading,
        fontSize = typography.scale.lg.fontSize,
        fontWeight = FontWeight.SemiBold,
    )
    val summary = GalleryTexts.page.summary(
        pages = demos.size.toLong(),
        examples = demos.sumOf { demo -> demo.sections.size }.toLong(),
        categories = byCategory.size.toLong(),
    )
    ScreenFrame {
        Column(modifier = Modifier.widthIn(max = 960.dp), verticalArrangement = Arrangement.spacedBy(40.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Kiro UI", modifier = Modifier.semantics { heading() }, style = title)
                Text(
                    text = summary.text(),
                    color = theme.colors.content.subtle,
                )
            }
            GalleryCategory.entries.forEach { category ->
                byCategory[category]?.let { found ->
                    CategoryLinks(category = category, demos = found, style = heading) { demo ->
                        val _ = scope.launch { val _ = pages.openDemo(demo) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryLinks(
    category: GalleryCategory,
    demos: List<GalleryDemo>,
    style: TextStyle,
    onOpen: (GalleryDemo) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon = category.icon, contentDescription = null)
            Text(text = category.title.text(), modifier = Modifier.semantics { heading() }, style = style)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            demos.forEach { demo -> DemoLink(demo = demo, onOpen = onOpen) }
        }
    }
}

@Composable
private fun DemoLink(demo: GalleryDemo, onOpen: (GalleryDemo) -> Unit) {
    Item(modifier = Modifier.width(231.dp), variant = ItemVariant.Outline, onClick = { onOpen(demo) }) {
        ItemContent {
            ItemTitle(text = demo.name)
            demo.contents?.let { parts -> ItemDescription(text = parts) }
        }
    }
}

private val GalleryDemo.contents: String?
    get() {
        val titles = sections.map { section -> section.title }
        val components = titles.map { title -> title.substringBefore(SEPARATOR) }
        val isShared = titles.any { title -> SEPARATOR in title }
        val parts = components.distinct().takeIf { isShared } ?: titles.filter { title -> title != name }
        return parts.takeIf { sections.size > 1 }?.joinToString(separator = SEPARATOR)
    }

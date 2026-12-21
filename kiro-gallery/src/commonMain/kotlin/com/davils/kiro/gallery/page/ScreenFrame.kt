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

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import kotlinx.coroutines.launch

private val IndexBreakpoint: Dp = 1_100.dp

@Composable
internal fun ScreenFrame(
    modifier: Modifier = Modifier,
    scroll: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit,
) {
    ScrollArea(modifier = modifier.fillMaxSize(), verticalState = scroll) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { content() }
    }
}

@Composable
internal fun DemoScreen(demo: GalleryDemo) {
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val offsets = remember(demo) { mutableStateMapOf<Int, Int>() }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isIndexed = demo.sections.size > 1 && maxWidth >= IndexBreakpoint
        Row(modifier = Modifier.fillMaxSize()) {
            ScreenFrame(modifier = Modifier.weight(1f).fillMaxHeight(), scroll = scroll) {
                DemoPage(demo = demo) { index, offset -> offsets[index] = offset }
            }
            if (isIndexed) {
                SectionIndex(
                    sections = demo.sections,
                    active = activeSectionOf(scroll = scroll.value, offsets = offsets),
                    onOpen = { index ->
                        val _ = scope.launch { scroll.animateScrollTo(offsets[index] ?: 0) }
                    },
                )
            }
        }
    }
}

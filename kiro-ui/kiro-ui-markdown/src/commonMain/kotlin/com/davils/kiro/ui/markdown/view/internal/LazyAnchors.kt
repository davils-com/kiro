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

package com.davils.kiro.ui.markdown.view.internal

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.davils.kiro.ui.markdown.internal.NameMap

@Composable
internal fun LazyAnchors(rendering: Rendering, listState: LazyListState) {
    val document = rendering.document
    val anchors = rendering.anchors
    DisposableEffect(document, anchors, listState) {
        val places = headingPlaces(document) + footnotePlaces(document)
        val distant = NameMap<Anchor>()
        places.forEach { [name, index] -> distant[name] = Anchor { listState.scrollToItem(index) } }
        anchors.setDistant(distant)
        onDispose { anchors.removeDistant(distant) }
    }
}

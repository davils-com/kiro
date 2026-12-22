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

package com.davils.kiro.ui.components.tour

import androidx.compose.ui.geometry.Rect

internal class TourOwners(private val targets: MutableMap<String, Rect>) {
    private val nodes: MutableMap<String, List<TourTargetNode>> = mutableMapOf()

    fun enter(node: TourTargetNode, key: String) {
        nodes[key] = nodes[key].orEmpty() + node
        show(node = node, key = key)
    }

    fun show(node: TourTargetNode, key: String) {
        val bounds = node.bounds ?: return
        if (nodes[key]?.lastOrNull() === node) targets[key] = bounds
    }

    fun leave(node: TourTargetNode, key: String) {
        val rest = nodes[key].orEmpty().filterNot { other -> other === node }
        nodes[key] = rest
        targets.remove(key)
        rest.lastOrNull()?.let { next -> show(node = next, key = key) }
    }
}

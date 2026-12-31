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

package com.davils.kiro.ui.components.docking.part

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember

private val whole: () -> Float = { 1f }

@Composable
internal fun <T : Any> revealsOf(
    parts: List<T>,
    open: Collection<T>,
    animation: AnimationSpec<Float>,
    isBesideOthers: Boolean = false,
    canLeave: (T) -> Boolean = { _ -> true },
): Map<T, () -> Float> {
    val held = remember { mutableMapOf<T, Reveal>() }
    val isFirst = held.isEmpty()
    parts.forEach { part -> val _ = held.getOrPut(part) { Reveal(isOpen = isFirst && part in open) } }
    held.keys.retainAll(parts.toSet())
    val isAnimated = isBesideOthers || open.any { part -> held[part]?.isShown == true }
    val shown = parts.mapNotNull { part ->
        key(part) {
            val reveal = held.getValue(part)
            val isOpen = part in open
            LaunchedEffect(reveal, isOpen) {
                reveal.follow(isOpen = isOpen, isAnimated = isAnimated, animation = animation)
            }
            val isLeaving = isAnimated && reveal.isShown && canLeave(part)
            val fraction = { reveal.fraction }.takeIf { isAnimated } ?: whole
            (part to fraction).takeIf { isOpen || isLeaving }
        }
    }
    return shown.toMap()
}

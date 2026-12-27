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

package com.davils.kiro.ui.components.toast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import kotlinx.coroutines.delay
import kotlin.time.Duration

@Composable
internal fun ToastTimers(toaster: ToasterState, shown: List<Toast>, isPaused: Boolean, tick: Duration) {
    toaster.toasts.forEach { toast ->
        key(toast.id) {
            ToastTimer(toast = toast, toaster = toaster, isShown = toast in shown, isPaused = isPaused, tick = tick)
        }
    }
}

@Composable
private fun ToastTimer(toast: Toast, toaster: ToasterState, isShown: Boolean, isPaused: Boolean, tick: Duration) {
    val life = toaster.lifeOf(toast.id)
    life.follow(toast.duration)
    val hasTimer = toast.duration != null
    val isLeaving = toaster.isLeaving(toast.id)
    LaunchedEffect(key1 = toast.id, key2 = toast.duration, key3 = isPaused) {
        while (hasTimer && !isPaused && life.remaining > 0) {
            delay(tick)
            life.remaining -= tick.inWholeMilliseconds
        }
        if (hasTimer && life.remaining <= 0) toaster.dismiss(toast.id)
    }
    LaunchedEffect(key1 = isLeaving, key2 = isShown) { if (isLeaving && !isShown) toaster.remove(toast.id) }
}

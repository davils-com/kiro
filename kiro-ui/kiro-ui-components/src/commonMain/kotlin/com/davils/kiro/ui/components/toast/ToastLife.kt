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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import kotlin.time.Duration

@Stable
internal class ToastLife {
    private var duration: Duration? = null
    private var spoken: String? = null

    var remaining: Long by mutableLongStateOf(0L)

    fun follow(duration: Duration?) {
        if (duration == this.duration) return
        this.duration = duration
        remaining = duration?.inWholeMilliseconds ?: 0L
    }

    fun isNews(text: String): Boolean {
        val isNews = text != spoken
        spoken = text
        return isNews
    }
}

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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

internal class HeardToasts(private val isBroken: Boolean = false) : WindowsToastListener {
    val heard: MutableList<String> = mutableListOf()

    override fun activated(tag: String, arguments: String) {
        hear("activated $tag $arguments")
    }

    override fun dismissed(tag: String, reason: Int) {
        hear("dismissed $tag $reason")
    }

    override fun failed(tag: String, code: Int) {
        hear("failed $tag $code")
    }

    private fun hear(event: String) {
        heard += event
        check(!isBroken) { "Broken" }
    }
}

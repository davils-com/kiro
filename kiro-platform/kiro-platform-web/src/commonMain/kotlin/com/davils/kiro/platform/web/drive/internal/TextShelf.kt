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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.resource.WebResource

internal class TextShelf(private val texts: List<Pair<String, WebResource>> = emptyList()) {
    fun with(name: String, text: WebResource): TextShelf = TextShelf((texts + (name to text)).takeLast(ROOM))

    fun find(name: String): WebResource? {
        val text = texts.firstOrNull { [known, _] -> known == name }
        return text?.second
    }

    private companion object {
        const val ROOM: Int = 8
    }
}

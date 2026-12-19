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

package com.davils.kiro.translation.data.internal

import java.io.InputStream

private const val ROOT: String = "/com/davils/kiro/translation/data/"

internal object Resources {
    fun text(path: String): String {
        val stream = requireNotNull(Resources.javaClass.getResourceAsStream(ROOT + path)) { "The data has no $path" }
        val bytes = stream.use(InputStream::readAllBytes)
        return bytes.decodeToString()
    }

    fun entries(path: String): List<Pair<String, String>> {
        val all = text(path).lines()
        val lines = all.filter(String::isNotEmpty)
        return lines.map { line -> line.substringBefore('=') to line.substringAfter('=') }
    }
}

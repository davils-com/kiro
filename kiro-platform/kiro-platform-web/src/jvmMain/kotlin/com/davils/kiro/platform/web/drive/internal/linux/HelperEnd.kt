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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.PlainText
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason

internal object HelperEnd {
    private const val NOT_STARTED: Int = 127
    private const val SIGNALS: Int = 128
    private const val ABSENT: String = "libwebkit2gtk-4.1.so.0: cannot open"
    private const val MISSING: String = "webkit2gtk-4.1 is not installed"

    fun of(code: Int?, said: String): WebFailure {
        val lines = said.lineSequence().map(PlainText::of)
        val words = lines.lastOrNull(String::isNotBlank)
        if (code == NOT_STARTED) {
            val reason = words?.takeUnless { line -> ABSENT in line } ?: MISSING
            return WebFailure(reason = WebFailureReason.EngineMissing, detail = reason)
        }
        val end = code?.let { number -> "the helper ended with ${nameOf(number)}" } ?: "the helper went silent"
        val detail = listOfNotNull(end, words).joinToString(", last said: ")
        return WebFailure(reason = WebFailureReason.Crashed, detail = detail)
    }

    private fun nameOf(code: Int): String = "signal ${code - SIGNALS}".takeIf { code > SIGNALS } ?: code.toString()
}

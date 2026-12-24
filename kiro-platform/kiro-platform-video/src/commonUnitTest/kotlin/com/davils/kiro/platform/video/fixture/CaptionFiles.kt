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

package com.davils.kiro.platform.video.fixture

import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kiro.platform.video.caption.captionsOf
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull

internal object CaptionFiles {
    const val TIME: String = "00:01.000 --> 00:02.000"

    const val WEB: String =
        """
            |WEBVTT - A film
            |
            |NOTE nothing --> here
            |and more
            |
            |STYLE
            |::cue { color: red }
            |
            |first
            |00:01.500 --> 00:02.000
            |Hello
            |there
            |
            |01:00:00.000 --> 01:00:01.000 align:end line:10% position:25%,line-left
            |Up
        """.trimMargin()

    const val SUB: String =
        """
            |1
            |00:00:01,000 --> 00:00:02,000
            |{\an8}<i>Up</i> <font color="red">here</font>
            |
            |2
            |00:00:03,000 --> 00:00:04,000
            |{\an4}Left
            |
            |3
            |00:00:05,000 --> 00:00:06,000
            |{\an3}Right
        """.trimMargin()

    fun of(text: String, settings: String = "", time: String = TIME): String = listOf(
        "WEBVTT",
        "",
        "$time $settings",
        text,
    ).joinToString(separator = "\n")

    fun read(text: String): Captions = checkNotNull(captionsOf(text).getOrNull()) { "The captions cannot be read" }

    fun single(text: String, settings: String = ""): Caption {
        val captions = read(of(text = text, settings = settings))
        return captions.all.single()
    }

    fun reasonOf(text: String): VideoFailureReason? = captionsOf(text).failureOrNull()?.reason

    suspend fun reasonOf(source: FakeSource): VideoFailureReason? = captionsOf(source).failureOrNull()?.reason
}

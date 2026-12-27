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

package com.davils.kiro.platform.video.caption.internal

import com.davils.kiro.platform.video.Limits
import com.davils.kiro.platform.video.VideoFailure
import com.davils.kiro.platform.video.VideoFailureReason
import com.davils.kiro.platform.video.caption.Caption
import com.davils.kiro.platform.video.caption.Captions
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.yield

private fun failed(reason: VideoFailureReason): Outcome<Captions, VideoFailure> = Outcome.Failure(VideoFailure(reason))

internal class CaptionBlocks private constructor(private val lines: Iterator<String>) {
    private val captions = mutableListOf<Caption>()
    private val block = mutableListOf<String>()

    private inline fun read(onLine: (count: Int) -> Unit): Outcome<Captions, VideoFailure> {
        val first = lines.next()
        var count = 1
        take(first)
        while (lines.hasNext() && captions.size <= Limits.CAPTIONS) {
            take(lines.next())
            count++
            onLine(count)
        }
        finish()
        val isTooLong = captions.size > Limits.CAPTIONS
        val isKnown = isMark(first) || captions.isNotEmpty()
        val reason = VideoFailureReason.TooLarge.takeIf { isTooLong }
            ?: VideoFailureReason.UnknownFormat.takeUnless { isKnown }
        return reason?.let(::failed) ?: Outcome.Success(Captions(captions))
    }

    private fun take(line: String) {
        val isEnd = line.isBlank()
        if (isEnd) finish()
        if (!isEnd) block += line
    }

    private fun finish() {
        captions += listOfNotNull(caption())
        block.clear()
    }

    private fun isMark(line: String): Boolean = line.substringBefore(' ').substringBefore('\t') == MARK

    private fun caption(): Caption? {
        val index = block.take(2).indexOfFirst { line -> CaptionTimes.ARROW in line }
        val line = block.getOrNull(index)
        val times = line?.let(CaptionTimes::of)
        val isRight = times != null && times.end >= times.start
        if (!isRight) return null
        val content = block.drop(index + 1).joinToString(separator = "\n")
        val [place, text] = CaptionSettings.of(settings = times.settings, content = content)
        return Caption(start = times.start, end = times.end, spans = CaptionMarkup.spansOf(text), place = place)
    }

    companion object {
        private const val MARK: String = "WEBVTT"
        private const val LINES: Int = 1_000
        private const val BYTE_ORDER: String = "\uFEFF"

        fun read(text: String): Outcome<Captions, VideoFailure> =
            blocksOf(text)?.read {} ?: failed(VideoFailureReason.TooLarge)

        suspend fun readSharing(text: String): Outcome<Captions, VideoFailure> {
            val blocks = blocksOf(text) ?: return failed(VideoFailureReason.TooLarge)
            return blocks.read { count -> if (count % LINES == 0) yield() }
        }

        private fun blocksOf(text: String): CaptionBlocks? {
            val lines = text.removePrefix(BYTE_ORDER).lineSequence()
            return CaptionBlocks(lines.iterator()).takeIf { text.length <= Limits.TEXT }
        }
    }
}

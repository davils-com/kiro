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

package com.davils.kiro.platform.audio.decode.internal.ogg

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed

internal class OggGap(private val feed: ByteFeed) {
    private var skipped = 0
    private var broken = 0

    suspend fun end(): OggPage? {
        var page: OggPage? = null
        while (page == null && feed.fill(1)) page = first()
        if (page == null && broken > 0) throw AudioException(AudioFailureReason.Damaged, feed.position)
        return page
    }

    private suspend fun first(): OggPage? {
        val isMarked = OggPage.isMarked(feed)
        val page = OggPage.read(feed)
        if (page == null) {
            feed.skip(1)
            skipped++
            if (isMarked) broken++
        }
        val isLost = skipped > Limits.SEARCH || broken > MOST_BROKEN
        if (isLost) throw AudioException(AudioFailureReason.Damaged, feed.position)
        return page?.takeIf(OggPage::isFirst)
    }

    private companion object {
        const val MOST_BROKEN: Int = 16
    }
}

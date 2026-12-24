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

package com.davils.kiro.platform.audio.fixture

import com.davils.kore.core.failure.isolated
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger

internal class Lure : AutoCloseable {
    private val server = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())
    private val asked = AtomicInteger()
    private val address = "http://127.0.0.1:${server.localPort}"

    val visits: Int get() = asked.get()

    val lists: List<String> = listOf(
        """
            |#EXTM3U
            |#EXT-X-VERSION:3
            |#EXT-X-TARGETDURATION:2
            |#EXT-X-MEDIA-SEQUENCE:0
            |#EXTINF:2.0,
            |$address/piece.ts
            |#EXT-X-ENDLIST
            |
        """.trimMargin(),
        """
            |<?xml version="1.0"?>
            |<MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT2S"
            |minBufferTime="PT1S" profiles="urn:mpeg:dash:profile:isoff-on-demand:2011"><Period>
            |<AdaptationSet mimeType="audio/mp4"><Representation id="1" bandwidth="1000" codecs="mp4a.40.2">
            |<BaseURL>$address/sound.mp4</BaseURL><SegmentBase indexRange="0-100"><Initialization range="0-50"/>
            |</SegmentBase></Representation></AdaptationSet></Period></MPD>
            |
        """.trimMargin(),
    )

    init {
        val _ = Thread.ofVirtual().start {
            val _ = isolated {
                while (!server.isClosed) server.accept().use { asked.incrementAndGet() }
            }
        }
    }

    override fun close() {
        server.close()
    }

    private companion object {
        const val BACKLOG: Int = 8
    }
}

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

import com.davils.kiro.platform.audio.source.MediaSource
import com.davils.kiro.platform.audio.source.mediaSourceOf
import com.davils.kore.core.failure.isolated
import kotlinx.io.bytestring.ByteString
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.atomic.AtomicInteger

internal class Lure : AutoCloseable {
    private val server = ServerSocket(0, BACKLOG, InetAddress.getLoopbackAddress())
    private val asked = AtomicInteger()
    private val address = "http://127.0.0.1:${server.localPort}/film.mp4"

    val visits: Int get() = asked.get()

    val lists: List<MediaSource> = listOf(
        """
            |#EXTM3U
            |#EXT-X-VERSION:3
            |#EXT-X-TARGETDURATION:2
            |#EXT-X-MEDIA-SEQUENCE:0
            |#EXTINF:2.0,
            |$address
            |#EXT-X-ENDLIST
            |
        """.trimMargin(),
        """
            |<?xml version="1.0"?>
            |<MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT2S"
            |minBufferTime="PT1S" profiles="urn:mpeg:dash:profile:isoff-on-demand:2011"><Period>
            |<AdaptationSet mimeType="video/mp4"><Representation id="1" bandwidth="1000" codecs="avc1.42E01E">
            |<BaseURL>$address</BaseURL><SegmentBase indexRange="0-100"><Initialization range="0-50"/>
            |</SegmentBase></Representation></AdaptationSet></Period></MPD>
            |
        """.trimMargin(),
    ).map { text -> mediaSourceOf(ByteString(text.encodeToByteArray())) }

    init {
        val _ = Thread.ofVirtual().start {
            val _ = isolated {
                while (!server.isClosed) server.accept().use { asked.incrementAndGet() }
            }
        }
    }

    fun film(name: String): MediaSource = mediaSourceOf(ByteString(pointing(Films.bytesOf(name))))

    fun pointer(): MediaSource {
        val text = "$address\u0000".encodeToByteArray()
        val body = ByteArray(WORD) + "url ".encodeToByteArray() + bytesOf(text.size) + text
        val whole = listOf("rdrf", "rmda", "rmra", "moov").fold(body) { inner, name -> atom(name = name, body = inner) }
        return mediaSourceOf(ByteString(whole))
    }

    private fun pointing(atoms: ByteArray): ByteArray {
        var place = 0
        var made = ByteArray(0)
        while (place < atoms.size) {
            val short = numberAt(bytes = atoms, place = place)
            val head = HEAD.takeIf { short != 1 } ?: LONG_HEAD
            val size = short.takeIf { short != 1 } ?: numberAt(bytes = atoms, place = place + HEAD + WORD)
            val name = atoms.decodeToString(startIndex = place + WORD, endIndex = place + HEAD)
            val body = atoms.copyOfRange(fromIndex = place + head, toIndex = place + size)
            made += atom(name = name, body = bodyOf(name = name, body = body))
            place += size
        }
        return made
    }

    private fun bodyOf(name: String, body: ByteArray): ByteArray {
        if (name in parents) return pointing(body)
        val reference = ByteArray(WORD) + "$address\u0000".encodeToByteArray()
        val pointer = body.copyOf(HEAD) + atom(name = "url ", body = reference)
        return pointer.takeIf { name == "dref" } ?: body
    }

    private fun atom(name: String, body: ByteArray): ByteArray =
        bytesOf(body.size + HEAD) + name.encodeToByteArray() + body

    private fun bytesOf(number: Int): ByteArray =
        ByteArray(WORD) { index -> (number shr (WORD - 1 - index) * Byte.SIZE_BITS).toByte() }

    private fun numberAt(bytes: ByteArray, place: Int): Int = (0..<WORD).fold(0) { value, index ->
        value shl Byte.SIZE_BITS or (bytes[place + index].toInt() and BYTE)
    }

    override fun close() {
        server.close()
    }

    private companion object {
        const val BACKLOG: Int = 8
        const val WORD: Int = 4
        const val HEAD: Int = 8
        const val LONG_HEAD: Int = 16
        const val BYTE: Int = 0xFF
        val parents: Set<String> = setOf("moov", "trak", "mdia", "minf", "dinf")
    }
}

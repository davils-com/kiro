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

package com.davils.kiro.platform.video.decode.internal.macos

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kiro.platform.foreign.macos.DispatchQueue
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.platform.foreign.macos.ObjectiveMethod
import com.davils.kiro.platform.foreign.releaseAll
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.ConcurrentHashMap

@DavilsPlatformBinding
internal class MovieLoader(private val bytes: NativeBytes, private val type: String) {
    private val queue = DispatchQueue.create("com.davils.kiro.video")
    private val delegate = builtOn({ queue?.close() }) { ObjectiveC.ask(kind, "new") }

    @Volatile
    private var isClosed = false

    init {
        loaders[delegate.address()] = this
    }

    fun serve(asset: MemorySegment) {
        val loader = ObjectiveC.ask(asset, "resourceLoader")
        ObjectiveC.tell(loader, "setDelegate:queue:", delegate, checkNotNull(queue).queue)
    }

    fun close() {
        isClosed = true
        val _ = loaders.remove(delegate.address())
        releaseAll({ ObjectiveC.pooled { ObjectiveC.release(delegate) } }, { queue?.close() })
    }

    private fun answer(request: MemorySegment) {
        val about = ObjectiveC.ask(request, "contentInformationRequest")
        if (!ObjectiveC.isNil(about)) describe(about)
        val wanted = ObjectiveC.ask(request, "dataRequest")
        val isEmpty = ObjectiveC.isNil(wanted)
        if (isEmpty) return ObjectiveC.tell(request, "finishLoading")
        val start = ObjectiveC.number(wanted, "requestedOffset")
        val length = minOf(a = ObjectiveC.number(wanted, "requestedLength"), b = bytes.size - start)
        ahead(request = ObjectiveC.ask(request, "retain"), place = start, end = start + length)
    }

    private fun ahead(request: MemorySegment, place: Long, end: Long) {
        val isQueued = queue?.async(isRequired = true) {
            val given = isolated { ObjectiveC.pooled { give(request = request, place = place, end = end) } }
            val next = given.getOrDefault(LOST)
            if (next in 0 until end) ahead(request = request, place = next, end = end)
            if (next !in 0 until end) finish(request = request, isWhole = next >= end)
        }
        if (isQueued != true) finish(request = request, isWhole = false)
    }

    private fun give(request: MemorySegment, place: Long, end: Long): Long {
        val isLeft = isClosed || ObjectiveC.flag(request, "isCancelled")
        val size = minOf(a = PIECE, b = end - place).takeUnless { isLeft } ?: return LOST
        val wanted = ObjectiveC.ask(request, "dataRequest")
        val count = piece(wanted = wanted, place = place, size = size)
        return (place + count).takeIf { count > 0 || size <= 0L } ?: LOST
    }

    private fun finish(request: MemorySegment, isWhole: Boolean) {
        releaseAll(
            { ObjectiveC.pooled { end(request = request, isWhole = isWhole) } },
            { ObjectiveC.release(request) },
        )
    }

    private fun end(request: MemorySegment, isWhole: Boolean) {
        val isOpen = !ObjectiveC.flag(request, "isCancelled")
        if (isOpen && isWhole) ObjectiveC.tell(request, "finishLoading")
        if (isOpen && !isWhole) ObjectiveC.tell(request, "finishLoadingWithError:", MemorySegment.NULL)
    }

    private fun describe(about: MemorySegment) {
        ObjectiveC.tell(about, "setContentType:", ObjectiveC.string(type))
        ObjectiveC.tell(about, "setContentLength:", bytes.size)
        ObjectiveC.tell(about, "setByteRangeAccessSupported:", 1.toByte())
    }

    private fun piece(wanted: MemorySegment, place: Long, size: Long): Int = Arena.ofConfined().use { arena ->
        val memory = arena.allocate(size)
        val count = bytes.read(at = place, into = memory)
        if (count > 0) {
            val data = ObjectiveC.ask(Movies.type("NSData"), "dataWithBytes:length:", memory, count.toLong())
            ObjectiveC.tell(wanted, "respondWithData:", data)
        }
        count
    }

    companion object {
        private const val PIECE: Long = 1L shl 18
        private const val LOST: Long = -1
        private const val PARAMETERS: Int = 4

        private val loaders: MutableMap<Long, MovieLoader> = ConcurrentHashMap()

        private val kind: MemorySegment by lazy {
            val serve = Foreign.callback(
                parameters = List(PARAMETERS) { ValueLayout.ADDRESS },
                result = ValueLayout.JAVA_BYTE,
            ) { arguments ->
                val [self, _, _, request] = arguments.map { argument ->
                    argument as? MemorySegment ?: MemorySegment.NULL
                }
                val served = loaders[self.address()]?.answer(request)
                (1.takeIf { served != null } ?: 0).toByte()
            }
            val method = ObjectiveMethod(
                message = "resourceLoader:shouldWaitForLoadingOfRequestedResource:",
                types = "B@:@@",
                function = serve,
            )
            ObjectiveC.extend(name = "KiroMovieLoader", parent = Movies.type("NSObject"), methods = listOf(method))
        }
    }
}

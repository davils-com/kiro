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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.Arena
import java.lang.foreign.SymbolLookup
import java.lang.foreign.ValueLayout

/**
 * Opens sounds and videos with the codecs of Windows through the source reader of Media Foundation.
 *
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public object MediaFoundation {
    private const val VERSION: Int = 0x00020070
    private const val LITE: Int = 1
    private const val CONTENT_TYPE: String = "FC358289-3CB6-460C-A424-B6681260375A"
    private const val ATTRIBUTES: String = "2CD2D921-C447-44A7-A13C-4ADABFC247E3"
    private const val GET_NUMBER: Int = 7
    private const val GET_WIDE: Int = 8
    private const val GET_ID: Int = 10
    private const val ID_SIZE: Long = 16L
    private const val SET_NUMBER: Int = 21
    private const val SET_WIDE: Int = 22
    private const val SET_ID: Int = 24
    private const val SET_TEXT: Int = 25

    private val platform: SymbolLookup by lazy { Foreign.library("mfplat") }
    private val readers: SymbolLookup by lazy { Foreign.library("mfreadwrite") }

    /**
     * Whether this Windows comes with Media Foundation and it could be started.
     *
     * @since 1.0.0
     */
    public val isReady: Boolean by lazy {
        val started = isolated {
            ComObject.prepare() && Foreign.integer(platform.find("MFStartup").orElseThrow(), listOf(VERSION, LITE)) >= 0
        }
        started.getOrDefault(false)
    }

    /**
     * Creates an empty description of a format.
     *
     * @return the description, which the caller closes.
     * @throws IllegalStateException if Windows refused it.
     * @since 1.0.0
     */
    public fun mediaType(): ComObject = ComObject.asked { found -> call(platform, "MFCreateMediaType", found) }

    /**
     * Opens a reader on bytes.
     *
     * @param bytes the bytes, which stay open for as long as the reader.
     * @param type the media type of the bytes, or `null` to let Windows find it.
     * @param options the attributes of the reader that are switched on, by their identifiers.
     * @return the reader, which the caller closes.
     * @throws IllegalStateException if Windows cannot read them.
     * @since 1.0.0
     */
    public fun reader(bytes: NativeBytes, type: String?, options: List<String> = emptyList()): ComObject =
        Arena.ofConfined().use { arena ->
            streamOf(bytes).use { stream ->
                type?.let { name -> describe(arena = arena, stream = stream, type = name) }
                attributes(arena = arena, options = options).use { attributes ->
                    ComObject.asked { found ->
                        val function = "MFCreateSourceReaderFromByteStream"
                        call(readers, function, stream.address, attributes.address, found)
                    }
                }
            }
        }

    private fun streamOf(bytes: NativeBytes): ComObject = ComObject.of(ByteStream.of(bytes)).use { source ->
        ComObject.asked { found -> call(platform, "MFCreateMFByteStreamOnStream", source.address, found) }
    }

    private fun attributes(arena: Arena, options: List<String>): ComObject {
        val created = ComObject.asked { found -> call(platform, "MFCreateAttributes", found, options.size) }
        options.forEach { option -> created.call(SET_NUMBER, ComObject.idOf(arena, option), 1) }
        return created
    }

    private fun describe(arena: Arena, stream: ComObject, type: String) {
        stream.ask(0, ComObject.idOf(arena, ATTRIBUTES)).use { attributes ->
            val name = arena.allocateFrom(type, Charsets.UTF_16LE)
            attributes.call(SET_TEXT, ComObject.idOf(arena, CONTENT_TYPE), name)
        }
    }

    private fun call(library: SymbolLookup, function: String, vararg arguments: Any) {
        val status = Foreign.integer(library.find(function).orElseThrow(), arguments.asList())
        check(status >= 0) { "$function failed with ${status.toHexString()}" }
    }

    /**
     * Reads a number of 32 bits of a description.
     *
     * @param owner the description.
     * @param key the identifier of the number.
     * @return the number.
     * @throws IllegalStateException if the description has no such number.
     * @since 1.0.0
     */
    public fun number(owner: ComObject, key: String): Int = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ValueLayout.JAVA_INT)
        owner.call(GET_NUMBER, ComObject.idOf(arena, key), found)
        found.get(ValueLayout.JAVA_INT, 0L)
    }

    /**
     * Reads the two halves of a number of 64 bits of a description, such as a width and a height.
     *
     * @param owner the description.
     * @param key the identifier of the number.
     * @return the upper and the lower half.
     * @throws IllegalStateException if the description has no such number.
     * @since 1.0.0
     */
    public fun pair(owner: ComObject, key: String): Pair<Int, Int> = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ValueLayout.JAVA_LONG)
        owner.call(GET_WIDE, ComObject.idOf(arena, key), found)
        val value = found.get(ValueLayout.JAVA_LONG, 0L)
        (value ushr Int.SIZE_BITS).toInt() to value.toInt()
    }

    /**
     * Reads the first 32 bits of an identifier of a description. For a codec they are its four letters.
     *
     * @param owner the description.
     * @param key the identifier of the value.
     * @return the bits, the first letter in the lowest ones.
     * @throws IllegalStateException if the description has no such value.
     * @since 1.0.0
     */
    public fun code(owner: ComObject, key: String): Int = Arena.ofConfined().use { arena ->
        val found = arena.allocate(ID_SIZE, Int.SIZE_BYTES.toLong())
        owner.call(GET_ID, ComObject.idOf(arena, key), found)
        found.get(ValueLayout.JAVA_INT, 0L)
    }

    /**
     * Writes values into a description: identifiers as texts, numbers and pairs of numbers.
     *
     * @param owner the description.
     * @param values the values by their identifiers.
     * @throws IllegalStateException if the description refused a value.
     * @since 1.0.0
     */
    public fun describe(owner: ComObject, values: Map<String, Any>) {
        Arena.ofConfined().use { arena ->
            values.forEach { [key, value] -> write(arena = arena, owner = owner, key = key, value = value) }
        }
    }

    private fun write(arena: Arena, owner: ComObject, key: String, value: Any) {
        val id = ComObject.idOf(arena, key)
        when (value) {
            is String -> owner.call(SET_ID, id, ComObject.idOf(arena, value))
            is Int -> owner.call(SET_NUMBER, id, value)
            is Long -> owner.call(SET_WIDE, id, value)
        }
    }
}

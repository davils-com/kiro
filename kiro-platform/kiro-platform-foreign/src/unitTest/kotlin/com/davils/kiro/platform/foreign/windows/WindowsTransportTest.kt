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

package com.davils.kiro.platform.foreign.windows

import com.davils.kiro.platform.foreign.isWindowsSystemTest
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldNotBe
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val APP: String = "Kiro test"

private const val SIDE: Int = 16

private fun picture(): ByteArray {
    val written = ByteArrayOutputStream()
    val _ = ImageIO.write(BufferedImage(SIDE, SIDE, BufferedImage.TYPE_INT_RGB), "png", written)
    return written.toByteArray()
}

private fun play(transport: WindowsTransport) {
    transport.enable(isPlaying = true, hasNext = true, hasPrevious = false, speed = 1.0)
    transport.describe(title = "Grüße 🎵", artist = "", album = "Kiro", cover = picture())
    transport.place(length = 3.minutes, position = 5.seconds)
    transport.enable(isPlaying = false, hasNext = false, hasPrevious = true, speed = 1.5)
    transport.describe(title = "", artist = "Kiro", album = "", cover = null)
    transport.place(length = Duration.ZERO, position = Duration.ZERO)
    transport.clear()
}

class WindowsTransportTest : FunSpec({
    test("the media controls take what is played, twice, and nothing once closed").config(
        enabled = isWindowsSystemTest,
    ) {
        val listener = HeardTransport()
        val system = Win32System(isNativeAllowed = true, timeout = 1.minutes)
        val opened = system.window(name = APP, scope = WindowScope.TopLevel) { _, _, _ -> null }
        opened shouldNotBe null
        opened?.use { window ->
            repeat(2) {
                window.onThread {
                    val transport = WindowsTransport(window = window.handle, app = APP, listener = listener)
                    play(transport)
                    transport.close()
                    transport.close()
                    shouldThrow<IllegalStateException> { transport.clear() }
                }
            }
        }
        listener.heard.shouldBeEmpty()
    }
})

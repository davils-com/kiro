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

package com.davils.kiro.platform.audio.decode.internal.system

import com.davils.kiro.platform.audio.decode.internal.RawDecoder
import com.davils.kiro.platform.audio.decode.internal.system.linux.GstDecoder
import com.davils.kiro.platform.audio.decode.internal.system.macos.ToolboxDecoder
import com.davils.kiro.platform.audio.decode.internal.system.windows.FoundationDecoder
import com.davils.kiro.platform.audio.output.internal.DesktopSystem
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeBytes
import com.davils.kiro.platform.foreign.builtOn
import com.davils.kore.core.annotation.DavilsInternal

internal actual suspend fun systemDecoderOf(sound: SystemSound): RawDecoder? {
    if (!Foreign.isAllowed) return null
    val source = NativeBytes(size = sound.size, reading = sound::read)
    val decoder = builtOn(source::close) {
        source.watched(release = { made -> made?.close() }) { opened(sound = sound, source = source) }
    }
    if (decoder == null) source.close()
    return decoder?.let { raw -> CenterDecoder.of(raw = raw, sound = sound) }
}

private suspend fun opened(sound: SystemSound, source: NativeBytes): RawDecoder? = when (DesktopSystem.current) {
    DesktopSystem.MacOs -> ToolboxDecoder.open(sound = sound, source = source)
    DesktopSystem.Windows -> FoundationDecoder.open(sound = sound, source = source)
    DesktopSystem.Linux -> GstDecoder.open(sound = sound, source = source)
    DesktopSystem.Unknown -> null
}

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

package com.davils.kiro.platform.audio.decode.internal.system

import com.davils.kiro.platform.audio.AudioFailureReason
import com.davils.kiro.platform.audio.Limits
import com.davils.kiro.platform.audio.decode.internal.AudioException
import com.davils.kiro.platform.audio.decode.internal.ByteFeed
import com.davils.kiro.platform.audio.decode.internal.RawDecoder

internal actual suspend fun systemDecoderOf(sound: SystemSound): RawDecoder? {
    if (sound.size > Limits.WINDOW) throw AudioException(AudioFailureReason.TooLarge)
    return WebDecoder.open(sound = sound, bytes = ByteFeed(sound.reader).take(sound.size.toInt()))
}

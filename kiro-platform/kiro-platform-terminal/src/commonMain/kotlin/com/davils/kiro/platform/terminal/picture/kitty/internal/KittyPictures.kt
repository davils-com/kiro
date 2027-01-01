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

package com.davils.kiro.platform.terminal.picture.kitty.internal

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.PictureAnswer
import com.davils.kiro.platform.terminal.machine.internal.ReplyText
import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.picture.internal.PictureData
import com.davils.kiro.platform.terminal.picture.internal.PictureDesk
import com.davils.kiro.platform.terminal.picture.internal.PictureFault
import com.davils.kiro.platform.terminal.picture.internal.StoredPicture
import com.davils.kiro.platform.terminal.text.internal.Base64Texts

private val ANSWERS: Map<PictureFault, PictureAnswer> = mapOf(
    PictureFault.Broken to PictureAnswer.Invalid,
    PictureFault.TooLarge to PictureAnswer.TooLarge,
)

internal class KittyPictures(private val machine: Machine, desk: PictureDesk) {
    private val limit = machine.settings.pictureBytes
    private val data: KittyData = KittyData(limit)
    private val places: KittyPlaces = KittyPlaces(machine, desk)
    private val deletion: KittyDeletion = KittyDeletion(machine)
    private var upload: KittyUpload? = null

    private val actions: Map<Char, (KittyKeys, String) -> Unit> = mapOf(
        't' to ::start,
        'T' to ::start,
        'q' to ::start,
        'p' to { keys, _ -> put(keys) },
        'd' to { keys, _ -> deletion.run(keys) },
    )

    fun run(bytes: SequenceBytes) {
        val end = bytes.indexOf(';').takeIf { place -> place > 0 } ?: bytes.size
        val keys = KittyKeys(bytes.text(from = 1, to = end))
        val payload = bytes.text(from = (end + 1).coerceAtMost(bytes.size))
        val open = upload.takeIf { !keys.has("a") }
        if (open != null) return more(open = open, keys = keys, payload = payload)
        upload = null
        val action = actions[keys.letter(key = "a", default = 't')].takeIf { machine.settings.isPictureShown }
        if (action == null) return answer(keys, PictureAnswer.Unsupported)
        action(keys, payload)
    }

    private fun start(keys: KittyKeys, payload: String) {
        if (!data.isKnown(keys)) return answer(keys, PictureAnswer.Unsupported)
        more(open = KittyUpload(keys, limit), keys = keys, payload = payload)
    }

    private fun more(open: KittyUpload, keys: KittyKeys, payload: String) {
        open.bytes.add(Base64Texts.decode(payload))
        upload = open.takeIf { keys.isOpen }
        if (!keys.isOpen) finish(open)
    }

    private fun finish(done: KittyUpload) {
        val keys = done.keys
        val fault = done.bytes.fault?.let(ANSWERS::getValue)
        val content = done.bytes.take()?.let { bytes -> data.read(keys, bytes) }
        if (content == null) return answer(keys, fault ?: PictureAnswer.Broken)
        if (keys.letter(key = "a", default = 't') == 'q') return answer(keys, PictureAnswer.Done)
        keep(keys, content)
    }

    private fun keep(keys: KittyKeys, content: PictureData) {
        val stored = machine.pictures.add(
            data = content,
            id = keys.number("i"),
            number = keys.number("I"),
            shown = machine::picturesShown,
        )
        if (stored == null) return answer(keys, PictureAnswer.TooLarge)
        val isShown = keys.letter(key = "a", default = 't') == 'T'
        val answer = PictureAnswer.Done.takeIf { !isShown } ?: places.put(keys, stored)
        answer(keys = keys, answer = answer, stored = stored)
    }

    private fun put(keys: KittyKeys) {
        val stored = machine.pictures.withId(keys.number("i")) ?: machine.pictures.withNumber(keys.number("I"))
        if (stored == null) return answer(keys, PictureAnswer.Missing)
        answer(keys = keys, answer = places.put(keys, stored), stored = stored)
    }

    private fun answer(keys: KittyKeys, answer: PictureAnswer, stored: StoredPicture? = null) {
        val isQuiet = keys.isSilent || (keys.isOkSilent && answer == PictureAnswer.Done)
        val id = keys.number("i").takeIf { given -> given != 0L } ?: stored?.id ?: 0
        val number = keys.number("I")
        if (isQuiet || (id == 0L && number == 0L)) return
        val place = keys.number("p")
        machine.replies.raw(ReplyText.picture(id = id, number = number, place = place, answer = answer))
    }
}

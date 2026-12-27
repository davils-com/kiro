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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.bridge.WebBridge
import com.davils.kiro.platform.web.bridge.WebMessage
import com.davils.kore.core.failure.attempted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore

internal class Answers(private val bridge: WebBridge, private val scope: CoroutineScope) {
    private val house = Semaphore(EVERYBODY)
    private val room = MutableStateFlow(Semaphore(PARALLEL))

    fun renew() {
        room.value = Semaphore(PARALLEL)
    }

    fun take(origin: WebOrigin, call: BridgeCall, onReply: (String) -> Unit) {
        val handler = bridge.handlers[call.name] ?: return refuse(call = call, reason = "unknown", onReply = onReply)
        val place = placeIn(room.value) ?: return refuse(call = call, reason = "busy", onReply = onReply)
        val message = WebMessage(origin = origin, name = call.name, text = call.text)
        val running = scope.launch {
            val answered = attempted { handler.answer(message) }
            val text = answered.getOrNull()?.takeIf { answer -> answer.length <= BridgeCall.LONGEST }
            finish(call = call, text = text, onReply = onReply)
        }
        val _ = running.invokeOnCompletion { leave(place) }
    }

    private fun placeIn(page: Semaphore): Semaphore? {
        val isTaken = page.tryAcquire()
        val isInside = isTaken && house.tryAcquire()
        if (isTaken && !isInside) page.release()
        return page.takeIf { isInside }
    }

    private fun leave(place: Semaphore) {
        house.release()
        place.release()
    }

    private fun finish(call: BridgeCall, text: String?, onReply: (String) -> Unit) {
        if (text == null) return refuse(call = call, reason = "failed", onReply = onReply)
        if (call.id.isNotEmpty()) onReply(BridgeReply.answer(id = call.id, text = text))
    }

    private fun refuse(call: BridgeCall, reason: String, onReply: (String) -> Unit) {
        if (call.id.isNotEmpty()) onReply(BridgeReply.failure(id = call.id, text = reason))
    }

    private companion object {
        const val PARALLEL: Int = 32
        const val EVERYBODY: Int = 256
    }
}

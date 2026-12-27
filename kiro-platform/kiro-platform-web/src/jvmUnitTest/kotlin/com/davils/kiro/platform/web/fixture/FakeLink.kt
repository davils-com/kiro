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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteLink
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue

internal class FakeLink(
    override val problem: WebFailure = WebFailure(WebFailureReason.Crashed),
    private val isBlocked: Boolean = false,
) : RemoteLink {
    private val events = LinkedBlockingQueue<ByteArray>()
    private val end = CountDownLatch(1)

    val sent: ConcurrentLinkedQueue<String> = ConcurrentLinkedQueue()

    @Volatile
    var isClosed: Boolean = false

    fun says(event: RemoteEvent, fill: RemoteMessage.() -> Unit = {}) {
        events += told(event = event, fill = fill)
    }

    fun ends() {
        events += ByteArray(0)
    }

    override fun send(message: ByteArray) {
        if (isBlocked) end.await()
        check(!isClosed) { "The link is closed" }
        sent += message.toHexString()
    }

    override fun receive(): ByteArray? = events.take().takeIf(ByteArray::isNotEmpty)

    override fun close() {
        isClosed = true
        end.countDown()
        ends()
    }
}

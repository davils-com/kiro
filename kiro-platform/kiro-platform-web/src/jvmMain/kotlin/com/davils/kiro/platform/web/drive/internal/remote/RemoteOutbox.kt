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

package com.davils.kiro.platform.web.drive.internal.remote

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

internal class RemoteOutbox(private val link: RemoteLink) {
    private val parcels = Channel<RemoteParcel>(MOST) { parcel -> parcel.delivery.cancel() }
    private val waiting = AtomicLong()
    private val lane = Mutex()

    fun offer(message: ByteArray): Boolean {
        val parcel = RemoteParcel(message = message, weight = message.size.toLong())
        val isFitting = waiting.addAndGet(parcel.weight) <= LARGEST
        val isKept = isFitting && parcels.trySend(parcel).isSuccess
        if (!isKept) waiting.addAndGet(-parcel.weight)
        return isKept
    }

    suspend fun deliver(message: () -> ByteArray?) {
        lane.withLock {
            val parcel = RemoteParcel(message = message() ?: return, weight = 0)
            withContext(NonCancellable) { parcels.send(parcel) }
            parcel.delivery.join()
        }
    }

    suspend fun drain() {
        for (parcel in parcels) {
            try {
                link.send(parcel.message)
            } finally {
                val _ = parcel.delivery.complete(Unit)
            }
            val _ = waiting.addAndGet(-parcel.weight)
        }
    }

    fun close() {
        parcels.cancel()
    }

    private companion object {
        const val MOST: Int = 4_096
        const val LARGEST: Long = 64L * 1_048_576
    }
}

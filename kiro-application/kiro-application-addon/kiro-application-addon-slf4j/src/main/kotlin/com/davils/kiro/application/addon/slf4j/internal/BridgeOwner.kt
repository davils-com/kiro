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

package com.davils.kiro.application.addon.slf4j.internal

import com.davils.kheck.core.Logging
import com.davils.kheck.slf4j.Slf4jBridge
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

private val lock: ReentrantLock = ReentrantLock()

private val current: AtomicReference<BridgeOwner?> = AtomicReference()

internal class BridgeOwner {
    fun attach(logging: Logging) {
        lock.withLock {
            current.set(this)
            Slf4jBridge.attach(logging)
        }
    }

    fun detach() {
        lock.withLock { if (current.compareAndSet(this, null)) Slf4jBridge.detach() }
    }
}

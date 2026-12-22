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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.application.addon.instance.internal

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny

private const val TAKEN: Int = 0

private const val HELD: Int = 1

internal class WebLockElection(private val name: String) : Election {
    override suspend fun elect(): Seat {
        var release: JsAny? = null
        val granted = suspendCancellableCoroutine { continuation ->
            release = requested(name) { code -> if (continuation.isActive) continuation.resume(code) }
            continuation.invokeOnCancellation { release?.let(::released) }
        }
        val handle = release
        val seat: Seat = Seat.Taken.takeIf { _ -> granted == TAKEN }
            ?: handle?.takeIf { _ -> granted == HELD }?.let { found -> Seat.Held { released(found) } }
            ?: Seat.Broken
        return seat
    }

    override fun toString(): String = "WebLockElection"
}

@JsFun(
    """(name, granted) => {
        const locks = globalThis.navigator && globalThis.navigator.locks;
        if (!locks) { granted(2); return null; }
        let release = () => {};
        const held = new Promise((done) => { release = done; });
        locks.request(name, { ifAvailable: true }, (lock) => {
            if (!lock) { granted(0); return undefined; }
            granted(1);
            return held;
        }).catch(() => granted(2));
        return () => release();
    }""",
)
private external fun requested(name: String, granted: (Int) -> Unit): JsAny?

@JsFun("(release) => release()")
private external fun released(release: JsAny)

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

package com.davils.kiro.application.addon.system.internal

import java.util.concurrent.atomic.AtomicBoolean

internal class LoginState {
    private val isUnderWay: AtomicBoolean = AtomicBoolean(false)
    private val isCaughtUp: AtomicBoolean = AtomicBoolean(false)

    fun isToldAnew(isStarting: Boolean): Boolean {
        val isRepeated = isCaughtUp.getAndSet(false) && isStarting
        isUnderWay.set(isStarting)
        return !isRepeated
    }

    fun isMissed(isStarting: Boolean): Boolean {
        val isMissed = isUnderWay.getAndSet(isStarting) != isStarting
        if (isMissed) isCaughtUp.set(isStarting)
        return isMissed
    }

    override fun toString(): String = "LoginState(isUnderWay=${isUnderWay.get()})"
}

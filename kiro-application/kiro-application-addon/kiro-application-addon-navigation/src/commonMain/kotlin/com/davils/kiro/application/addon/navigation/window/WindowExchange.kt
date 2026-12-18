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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.guard.Denial

/**
 * The context of one run of the pipeline `kiro.navigation.window`, which every interceptor sees.
 *
 * An interceptor of the phase `admit` may [deny] the window; it then does not open and the open ends with
 * [WindowOpenResult.Denied]. An interceptor of the phase `settled` reads [result]. An interceptor that ends the run
 * with `finish` before the phase `open` denies it with [Denial.INTERCEPTED] unless it denied it itself.
 *
 * Not thread-safe: the interceptors of one run use it one after the other.
 *
 * @since 1.0.0
 */
public class WindowExchange internal constructor(internal val proceed: suspend () -> WindowOpenResult) {
    /**
     * The first denial an interceptor gave; `null` while the window is admitted.
     *
     * @since 1.0.0
     */
    public var denial: Denial? = null
        private set

    /**
     * How opening the window ended; `null` before the phase `open` ran it.
     *
     * @since 1.0.0
     */
    public var result: WindowOpenResult? = null
        internal set

    /**
     * Denies the window with [denial], unless another interceptor denied it first.
     *
     * @param denial the denial.
     * @since 1.0.0
     */
    public fun deny(denial: Denial) {
        this.denial = this.denial ?: denial
    }

    /**
     * Shows the code of the denial and the result.
     *
     * @return the exchange as text.
     * @since 1.0.0
     */
    override fun toString(): String = "WindowExchange(denial=${denial?.code.orEmpty()}, isSettled=${result != null})"
}

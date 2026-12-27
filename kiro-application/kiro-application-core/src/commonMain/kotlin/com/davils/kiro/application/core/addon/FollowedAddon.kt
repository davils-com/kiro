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

package com.davils.kiro.application.core.addon

import com.davils.kaddon.core.addon.AddonContext
import com.davils.kaddon.core.addon.AddonEvent
import com.davils.kaddon.core.addon.AddonId
import com.davils.konfetti.core.consume.Consumption
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The instance of an addon that need not be there, renewed whenever that addon starts or stops, because one that was
 * started anew has another instance.
 *
 * Thread-safe.
 *
 * @param T the type of the instance.
 * @param context the context of the addon that follows.
 * @param addon the addon that is followed.
 * @param name what the follower is called among the consumers of the events, unique for the followed addon.
 * @param find finds the instance that is there now.
 * @constructor Follows nothing yet.
 * @since 1.0.0
 */
@DavilsInternal
public class FollowedAddon<T : Any>(
    private val context: AddonContext,
    private val addon: AddonId,
    private val name: String,
    private val find: () -> T?,
) {
    private val held: MutableStateFlow<T?> = MutableStateFlow(null)

    /**
     * The instance, from [follow] on, or `null` while the addon does not run.
     *
     * @since 1.0.0
     */
    public val values: StateFlow<T?> = held.asStateFlow()

    /**
     * Follows the addon until [scope] ends.
     *
     * @param scope the scope of the follower.
     * @param onChange called with the instance at once and after every start and stop.
     * @return whether the events of the host can be heard; without them the instance is looked up once.
     * @since 1.0.0
     */
    public fun follow(scope: CoroutineScope, onChange: (T?) -> Unit = {}): Boolean {
        val refresh = {
            val found = find()
            held.value = found
            onChange(found)
        }
        val numbers = generateSequence(seed = 1) { number -> number + 1 }
        val attempts = numbers.map { number -> attached(number = number, scope = scope, refresh = refresh) }
        val offered = attempts.takeIf { AddonEvent.TOPIC in context.events }
        val consumption = offered?.first { found -> found !is Consumption.Duplicate }
        refresh()
        return consumption is Consumption.Attached
    }

    /**
     * Returns whether the addon was found, for logs and debuggers.
     *
     * @since 1.0.0
     */
    override fun toString(): String = "FollowedAddon($addon, isFound=${held.value != null})"

    private fun attached(number: Int, scope: CoroutineScope, refresh: () -> Unit): Consumption =
        context.events[AddonEvent.TOPIC].consume(name = "$name-$number", owner = scope) {
            handle { envelope -> if (envelope.payload.addon == addon) refresh() }
        }
}

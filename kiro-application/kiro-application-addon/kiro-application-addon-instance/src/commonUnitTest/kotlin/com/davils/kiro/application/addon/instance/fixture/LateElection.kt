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

package com.davils.kiro.application.addon.instance.fixture

import com.davils.kiro.application.addon.instance.internal.Election
import com.davils.kiro.application.addon.instance.internal.Seat
import kotlinx.coroutines.delay
import kotlin.time.Duration

internal class LateElection(private val pace: Duration, private val refusals: Int = 0) : Election {
    private var asked: Int = 0

    var taken: Int = 0
        private set

    var released: Int = 0
        private set

    override suspend fun elect(): Seat {
        asked += 1
        if (asked <= refusals) return Seat.Taken
        taken += 1
        delay(pace)
        return Seat.Held { released += 1 }
    }

    override fun toString(): String = "LateElection(taken=$taken, released=$released)"
}

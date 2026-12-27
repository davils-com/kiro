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

package com.davils.kiro.application.addon.navigation.host.internal

internal sealed interface HistoryEvent {
    object Changed : HistoryEvent {
        override fun toString(): String = "Changed"
    }

    object Retried : HistoryEvent {
        override fun toString(): String = "Retried"
    }

    object Stalled : HistoryEvent {
        override fun toString(): String = "Stalled"
    }

    class Popped(val marker: Int?) : HistoryEvent {
        override fun toString(): String = "Popped(${marker ?: "none"})"
    }
}

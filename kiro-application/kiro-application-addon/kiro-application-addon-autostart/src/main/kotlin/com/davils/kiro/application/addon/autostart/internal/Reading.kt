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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.UnsupportedReason

internal sealed interface Reading {
    object Absent : Reading {
        override fun toString(): String = "Absent"
    }

    object Ours : Reading {
        override fun toString(): String = "Ours"
    }

    object Foreign : Reading {
        override fun toString(): String = "Foreign"
    }

    object DisabledByUser : Reading {
        override fun toString(): String = "DisabledByUser"
    }

    object AwaitingApproval : Reading {
        override fun toString(): String = "AwaitingApproval"
    }

    object Managed : Reading {
        override fun toString(): String = "Managed"
    }

    object Stale : Reading {
        override fun toString(): String = "Stale"
    }

    object Unconfirmed : Reading {
        override fun toString(): String = "Unconfirmed"
    }

    object Unknown : Reading {
        override fun toString(): String = "Unknown"
    }

    class Failed(val failure: AutostartFailure) : Reading {
        override fun equals(other: Any?): Boolean = other is Failed && other.failure == failure

        override fun hashCode(): Int = failure.hashCode()

        override fun toString(): String = "Failed($failure)"
    }

    class Unsupported(val reason: UnsupportedReason) : Reading {
        override fun equals(other: Any?): Boolean = other is Unsupported && other.reason == reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "Unsupported($reason)"
    }
}

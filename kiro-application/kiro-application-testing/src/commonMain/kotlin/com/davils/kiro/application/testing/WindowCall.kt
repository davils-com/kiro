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

package com.davils.kiro.application.testing

import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.window.WindowGeometry
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowKind

/**
 * A request that a [RecordingWindowRouter] received, with the values it was called with.
 *
 * Two calls are equal when they are of the same kind and hold equal values; a window is compared by its identity.
 * The text of a call shows kind ids, window ids and route classes, never the values of a route.
 *
 * @since 1.0.0
 */
public sealed interface WindowCall {
    /**
     * A call of [com.davils.kiro.application.addon.navigation.window.WindowRouter.open].
     *
     * @property kind the kind of the window.
     * @property route the route the window was to show, or `null` for the start of its kind.
     * @since 1.0.0
     */
    public class Open(public val kind: WindowKind<*>, public val route: Route?) : WindowCall {
        override fun equals(other: Any?): Boolean = other is Open && other.kind == kind && other.route == route

        override fun hashCode(): Int = listOf(kind, route).hashCode()

        override fun toString(): String {
            val shown = route?.let { found -> found::class.simpleName } ?: "start"
            return "Open(${kind.id}, $shown)"
        }
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.window.WindowRouter.close].
     *
     * @property window the window.
     * @since 1.0.0
     */
    public class Close(public val window: WindowHandle) : WindowCall {
        override fun equals(other: Any?): Boolean = other is Close && other.window === window

        override fun hashCode(): Int = window.hashCode()

        override fun toString(): String = "Close(${window.id})"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.window.WindowRouter.closeAll].
     *
     * @property reason why the windows were to close.
     * @since 1.0.0
     */
    public class CloseAll(public val reason: LeaveReason) : WindowCall {
        override fun equals(other: Any?): Boolean = other is CloseAll && other.reason == reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "CloseAll($reason)"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.window.WindowRouter.focus].
     *
     * @property window the window.
     * @since 1.0.0
     */
    public class Focus(public val window: WindowHandle) : WindowCall {
        override fun equals(other: Any?): Boolean = other is Focus && other.window === window

        override fun hashCode(): Int = window.hashCode()

        override fun toString(): String = "Focus(${window.id})"
    }

    /**
     * A call of [com.davils.kiro.application.addon.navigation.window.WindowRouter.reportGeometry].
     *
     * @property window the window.
     * @property geometry the geometry the renderer reported.
     * @since 1.0.0
     */
    public class ReportGeometry(public val window: WindowHandle, public val geometry: WindowGeometry) : WindowCall {
        override fun equals(other: Any?): Boolean =
            other is ReportGeometry && other.window === window && other.geometry == geometry

        override fun hashCode(): Int = window.hashCode() * HASH_FACTOR + geometry.hashCode()

        override fun toString(): String = "ReportGeometry(${window.id}, $geometry)"

        private companion object {
            const val HASH_FACTOR: Int = 31
        }
    }
}

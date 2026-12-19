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

package com.davils.kiro.ui.window.notification

import com.davils.kore.core.annotation.DavilsInternal

/**
 * What a person did with a notification.
 *
 * @since 1.0.0
 */
@DavilsInternal
public sealed interface NotificationSignal {
    /**
     * The id of the notification.
     *
     * @since 1.0.0
     */
    public val id: String

    /**
     * The person clicked the notification itself.
     *
     * @since 1.0.0
     */
    public class Activated(override val id: String) : NotificationSignal {
        override fun equals(other: Any?): Boolean = other is Activated && id == other.id

        override fun hashCode(): Int = id.hashCode()

        override fun toString(): String = "Activated"
    }

    /**
     * The person clicked a button.
     *
     * @property button the id of the button.
     * @since 1.0.0
     */
    public class Pressed(override val id: String, public val button: String) : NotificationSignal {
        override fun equals(other: Any?): Boolean = other is Pressed && id == other.id && button == other.button

        override fun hashCode(): Int = listOf(id, button).hashCode()

        override fun toString(): String = "Pressed"
    }

    /**
     * The notification is gone, whether the person dismissed it or its time ran out.
     *
     * @since 1.0.0
     */
    public class Closed(override val id: String) : NotificationSignal {
        override fun equals(other: Any?): Boolean = other is Closed && id == other.id

        override fun hashCode(): Int = id.hashCode()

        override fun toString(): String = "Closed"
    }
}

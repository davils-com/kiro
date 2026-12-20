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

package com.davils.kiro.ui.core.testing

import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.Urgency

/**
 * An [Announcer] for tests that says nothing and remembers what it was given.
 *
 * Provide it through [com.davils.kiro.ui.core.accessibility.LocalAnnouncer]. Not thread-safe.
 *
 * @since 1.0.0
 */
public class AnnouncerMock : Announcer {
    private val said: MutableList<Pair<String, Urgency>> = mutableListOf()

    /**
     * What was announced, the oldest first.
     *
     * @since 1.0.0
     */
    public val announcements: List<Pair<String, Urgency>> get() = said.toList()

    override fun announce(text: String, urgency: Urgency) {
        said += text to urgency
    }

    /**
     * Forgets what was announced.
     *
     * @since 1.0.0
     */
    public fun clear() {
        said.clear()
    }

    override fun toString(): String = "AnnouncerMock(announcements=${said.size})"
}

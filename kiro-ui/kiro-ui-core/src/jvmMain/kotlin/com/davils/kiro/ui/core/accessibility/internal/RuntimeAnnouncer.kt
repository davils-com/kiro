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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.core.accessibility.internal

import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.jetbrains.AccessibleAnnouncer
import com.jetbrains.JBR
import java.awt.KeyboardFocusManager
import javax.accessibility.Accessible
import javax.swing.SwingUtilities

@DavilsPlatformBinding
internal object RuntimeAnnouncer : Announcer {
    private val voice: AccessibleAnnouncer? by lazy {
        JBR.getAccessibleAnnouncer().takeIf { JBR.isAccessibleAnnouncerSupported() }
    }

    override fun announce(text: String, urgency: Urgency) {
        val found = voice ?: return
        SwingUtilities.invokeLater {
            val window = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
            found.announce(window as? Accessible, text, priorityOf(urgency))
        }
    }

    private fun priorityOf(urgency: Urgency): Int = when (urgency) {
        Urgency.Polite -> AccessibleAnnouncer.ANNOUNCE_WITHOUT_INTERRUPTING_CURRENT_OUTPUT
        Urgency.Assertive -> AccessibleAnnouncer.ANNOUNCE_WITH_INTERRUPTING_CURRENT_OUTPUT
    }
}

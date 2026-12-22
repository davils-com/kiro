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

@file:OptIn(ExperimentalWasmJsInterop::class)

package com.davils.kiro.ui.core.accessibility.internal

import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.Urgency

internal object PageAnnouncer : Announcer {
    override fun announce(text: String, urgency: Urgency) {
        say(mode = modeOf(urgency), text = text)
    }
}

private fun modeOf(urgency: Urgency): String = when (urgency) {
    Urgency.Polite -> "polite"
    Urgency.Assertive -> "assertive"
}

@JsFun(
    """(mode, text) => {
        const id = 'kiro-announcer-' + mode;
        let region = document.getElementById(id);
        if (!region) {
            region = document.createElement('div');
            region.id = id;
            region.setAttribute('aria-live', mode);
            region.setAttribute('aria-atomic', 'true');
            region.style.cssText = 'position:fixed;width:1px;height:1px;margin:-1px;overflow:hidden;' +
                'clip-path:inset(50%);white-space:nowrap;pointer-events:none';
            document.body.appendChild(region);
        }
        region.kiroPending = [...(region.kiroPending ?? []), text];
        if (region.kiroPending.length > 1) return;
        region.textContent = '';
        setTimeout(() => {
            region.textContent = region.kiroPending.join('. ');
            region.kiroPending = [];
        }, 50);
    }""",
)
private external fun say(mode: String, text: String)

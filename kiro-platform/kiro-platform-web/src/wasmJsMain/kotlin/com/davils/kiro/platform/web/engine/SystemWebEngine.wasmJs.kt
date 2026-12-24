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

package com.davils.kiro.platform.web.engine

import com.davils.kiro.platform.web.drive.internal.DrivenEngine
import com.davils.kiro.platform.web.drive.internal.FrameDriver
import com.davils.kiro.platform.web.drive.internal.FrameScripts
import kotlinx.coroutines.Dispatchers

/**
 * Returns a frame inside of the page the application runs in.
 *
 * A browser keeps pages apart, so the application runs no scripts in a page and does not see where one goes that goes
 * on by itself. The browser still holds it to the addresses the policy names, and whoever comes after a page of the
 * application gets none of its messages. A page can refuse to be shown in a frame.
 *
 * A page the application brings along reaches no other file of it, so it holds its styles and scripts itself. A page
 * of another origin exchanges messages only when it speaks to the window around it itself. Nothing in a browser keeps
 * the scripts of a page from connecting to another computer over WebRTC, so a text nobody checked is best shown without
 * scripts.
 *
 * @return the engine.
 * @since 1.0.0
 */
public actual fun systemWebEngine(): WebEngine {
    val capabilities = WebCapabilities(
        isAvailable = FrameScripts.isBrowser(),
        engine = "Frame",
        hasResources = false,
        hasScripting = false,
        hasHistory = false,
        hasFind = false,
        hasPrint = false,
        isLayered = false,
    )
    return DrivenEngine(capabilities = capabilities, dispatcher = Dispatchers.Default, opener = FrameDriver)
}

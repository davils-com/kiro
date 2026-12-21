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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Which messages a [MessageWindow] receives.
 *
 * @since 1.0.0
 */
@DavilsInternal
public enum class WindowScope {
    /**
     * A message-only window below `HWND_MESSAGE`. It receives what is sent to it or registered for it, such as the
     * changes of the session, but no broadcast.
     *
     * @since 1.0.0
     */
    MessageOnly,

    /**
     * A top-level window that is never shown. It receives the broadcasts as well, such as `WM_TIMECHANGE`,
     * `WM_SETTINGCHANGE` and `WM_QUERYENDSESSION`, and may block the shutdown.
     *
     * @since 1.0.0
     */
    TopLevel,
}

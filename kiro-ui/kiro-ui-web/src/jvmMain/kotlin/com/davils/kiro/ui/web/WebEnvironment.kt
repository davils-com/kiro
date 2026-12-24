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

package com.davils.kiro.ui.web

import com.davils.kiro.ui.web.surface.internal.Blending

/**
 * What an application has to say before its first window opens, so it can draw over web pages.
 *
 * @since 1.0.0
 */
public object WebEnvironment {
    /**
     * Lets the application draw over web pages, such as menus and dialogs, where the system allows it. Without it pages
     * lie on top of everything.
     *
     * Compose reads this once, so this must be called in `main`, before the first window. An application that decided
     * about `compose.interop.blending` itself keeps its decision.
     *
     * @since 1.0.0
     */
    public fun prepare() {
        Blending.prepare()
    }
}

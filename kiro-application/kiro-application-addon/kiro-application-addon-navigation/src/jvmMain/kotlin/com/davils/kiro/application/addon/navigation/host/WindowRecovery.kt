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

package com.davils.kiro.application.addon.navigation.host

/**
 * What happens to a window whose content failed: while it was composed, measured or drawn, in an effect, or while it
 * handled a press or a key.
 *
 * Compose gives up everything a window shows after such a failure, not only the part that caused it.
 *
 * @since 1.0.0
 */
public enum class WindowRecovery {
    /**
     * The window shows a message and closes, and the failure reaches the handler of uncaught exceptions, as Compose
     * does it by default.
     *
     * @since 1.0.0
     */
    Fail,

    /**
     * The window is built anew at the same place, with the pages it had and their controllers. Whatever its content
     * remembered itself is lost.
     *
     * Whoever answers with it first takes away what failed, or the window fails again. A window that was built anew too
     * often within ten seconds ends as with [Fail]; three times are allowed unless the application says otherwise.
     *
     * @since 1.0.0
     */
    Rebuild,
}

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

package com.davils.kiro.platform.web.page

/**
 * Why something with a web page did not work.
 *
 * @since 1.0.0
 */
public enum class WebFailureReason {
    /**
     * The operating system has no web engine Kiro can use, such as WebKitGTK or the WebView2 Runtime.
     *
     * @since 1.0.0
     */
    EngineMissing,

    /**
     * The JVM does not run with `--enable-native-access` for Kiro.
     *
     * @since 1.0.0
     */
    NativeAccessDenied,

    /**
     * The engine here cannot do this.
     *
     * @since 1.0.0
     */
    Unsupported,

    /**
     * The policy does not allow it, or the operating system does not, such as `http` to a full name on macOS.
     *
     * @since 1.0.0
     */
    NotAllowed,

    /**
     * It is longer than Kiro hands on.
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * The page could not be loaded, for example without a network.
     *
     * @since 1.0.0
     */
    NotLoaded,

    /**
     * The certificate of the server is not valid.
     *
     * @since 1.0.0
     */
    NotTrusted,

    /**
     * The script threw, or the page left before it ended.
     *
     * @since 1.0.0
     */
    ScriptFailed,

    /**
     * It took too long.
     *
     * @since 1.0.0
     */
    TimedOut,

    /**
     * The process of the page ended. Loading it again starts another one.
     *
     * @since 1.0.0
     */
    Crashed,

    /**
     * The page is closed.
     *
     * @since 1.0.0
     */
    Closed,
}

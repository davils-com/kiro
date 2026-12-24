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
 * Where a page goes. Every function can be called from any thread, and does nothing after the page is closed.
 *
 * @since 1.0.0
 */
public interface WebNavigation {
    /**
     * Opens something. Whether that worked shows in the state of the page, also when the policy does not allow it.
     *
     * @param content what to open.
     * @since 1.0.0
     */
    public fun load(content: WebContent)

    /**
     * Loads the page again.
     *
     * @since 1.0.0
     */
    public fun reload()

    /**
     * Stops loading.
     *
     * @since 1.0.0
     */
    public fun stop()

    /**
     * Goes to the previous page.
     *
     * @since 1.0.0
     */
    public fun back()

    /**
     * Goes to the page [back] came from.
     *
     * @since 1.0.0
     */
    public fun forward()
}

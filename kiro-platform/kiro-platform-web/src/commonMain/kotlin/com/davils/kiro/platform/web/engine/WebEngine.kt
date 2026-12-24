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

import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kore.core.outcome.Outcome

/**
 * Opens web pages.
 *
 * @since 1.0.0
 */
public interface WebEngine {
    /**
     * What the engine can do here.
     *
     * @since 1.0.0
     */
    public val capabilities: WebCapabilities

    /**
     * Opens an empty page. Whoever opens it closes it.
     *
     * @param options what the page may do and what the application offers it. They stay for as long as it is open.
     * @return the page, or why there is none.
     * @since 1.0.0
     */
    public suspend fun open(options: WebOptions = WebOptions()): Outcome<WebPage, WebFailure>
}

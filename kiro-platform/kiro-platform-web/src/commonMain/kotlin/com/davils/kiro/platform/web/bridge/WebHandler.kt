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

package com.davils.kiro.platform.web.bridge

/**
 * Answers messages of a page.
 *
 * @since 1.0.0
 */
public fun interface WebHandler {
    /**
     * Answers a message. A page that called `kiro.ask` gets the answer; one that called `kiro.tell` does not wait for
     * it.
     *
     * A page gets at most 32 answers at the same time and all pages of a view together at most 256; what comes on
     * top is refused, and a `kiro.tell` is lost. A handler goes on when its page leaves, so that nothing it told last
     * is lost. Do not wait here for something that may never happen: send it with `kiro.on` once it does.
     *
     * @param message the message.
     * @return the answer, such as JSON. When this throws, the page learns only that it failed.
     * @since 1.0.0
     */
    public suspend fun answer(message: WebMessage): String
}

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

package com.davils.kiro.platform.web.resource

/**
 * The files an application brings along for its pages. A page reaches them under `kiro://app/`.
 *
 * @since 1.0.0
 */
public fun interface WebResources {
    /**
     * Finds a file.
     *
     * It runs beside others, but not beside any number: a page that asks for many files waits for its turn. A search
     * the page no longer wants is cancelled, so it has to heed its cancellation; one that blocks its thread keeps its
     * turn and delays the files after it.
     *
     * @param path where it is, such as `scripts/app.js`, without a slash in front and never with `..` in it.
     * @return the file, or `null` when there is none. A failure counts as none.
     * @since 1.0.0
     */
    public suspend fun find(path: String): WebResource?
}

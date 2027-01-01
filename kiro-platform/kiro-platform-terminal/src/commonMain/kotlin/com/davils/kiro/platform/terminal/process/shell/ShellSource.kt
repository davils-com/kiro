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

package com.davils.kiro.platform.terminal.process.shell

/**
 * Names shells the computer may have. [ShellSearch] keeps those that are there.
 *
 * @since 1.0.0
 */
public fun interface ShellSource {
    /**
     * Names the shells, the preferred ones first. Nothing is started to find them.
     *
     * @return the shells, of which some may not be there.
     * @since 1.0.0
     */
    public suspend fun find(): List<Shell>
}

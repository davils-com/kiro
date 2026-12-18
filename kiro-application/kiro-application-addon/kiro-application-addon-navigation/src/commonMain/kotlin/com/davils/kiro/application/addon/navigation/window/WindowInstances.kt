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

package com.davils.kiro.application.addon.navigation.window

/**
 * How many windows of one [WindowKind] may be open at a time.
 *
 * @since 1.0.0
 */
public enum class WindowInstances {
    /**
     * At most one: opening the kind again focuses the open window and navigates it to the route.
     *
     * @since 1.0.0
     */
    Single,

    /**
     * Any number, up to [com.davils.kiro.application.addon.navigation.Limits.MAX_WINDOWS] windows in all.
     *
     * @since 1.0.0
     */
    Multiple,
}

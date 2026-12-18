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

package com.davils.kiro.application.addon.navigation.guard

/**
 * What caused a [NavigationRequest].
 *
 * @since 1.0.0
 */
public enum class NavigationKind {
    /**
     * A navigation to a route, or a new stack.
     *
     * @since 1.0.0
     */
    Navigate,

    /**
     * Going back.
     *
     * @since 1.0.0
     */
    Back,

    /**
     * Going forward again, which opens the entry anew.
     *
     * @since 1.0.0
     */
    Forward,

    /**
     * Opening a link.
     *
     * @since 1.0.0
     */
    Link,

    /**
     * Restoring a snapshot.
     *
     * @since 1.0.0
     */
    Restore,

    /**
     * Following the redirect of a guard.
     *
     * @since 1.0.0
     */
    Redirect,

    /**
     * A reactive redirect whose condition turned true, or its return once the condition ended.
     *
     * @since 1.0.0
     */
    Condition,
}

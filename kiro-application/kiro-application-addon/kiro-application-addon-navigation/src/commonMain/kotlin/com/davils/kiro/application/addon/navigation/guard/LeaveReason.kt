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
 * Why an entry is closed.
 *
 * @since 1.0.0
 */
public enum class LeaveReason {
    /**
     * A navigation replaced or removed it.
     *
     * @since 1.0.0
     */
    Navigate,

    /**
     * The user went back.
     *
     * @since 1.0.0
     */
    Back,

    /**
     * Another page is shown over it, while it stays open below; asked only of a guard registered with
     * `isAskedWhenCovered`.
     *
     * @since 1.0.0
     */
    Cover,

    /**
     * Its view in a workspace is closed, such as its tab.
     *
     * @since 1.0.0
     */
    CloseView,

    /**
     * Its window is closed.
     *
     * @since 1.0.0
     */
    CloseWindow,

    /**
     * The application exits.
     *
     * @since 1.0.0
     */
    Exit,

    /**
     * The principal lost a role its destination requires; closed by force, without asking.
     *
     * @since 1.0.0
     */
    Revoked,

    /**
     * The addon of its destination was unloaded; closed by force, without asking.
     *
     * @since 1.0.0
     */
    Withdrawn,

    /**
     * It was never opened, because its controller or a section failed while it was created.
     *
     * @since 1.0.0
     */
    Abandoned,

    /**
     * A reactive redirect replaced or removed it, or ended and returned past it.
     *
     * @since 1.0.0
     */
    Condition,

    /**
     * The stack was full and dropped it as one of its oldest entries, as
     * [com.davils.kiro.application.addon.navigation.stack.StackOverflow.DropOldest] says; closed by force, without
     * asking.
     *
     * @since 1.0.0
     */
    Overflow,
}

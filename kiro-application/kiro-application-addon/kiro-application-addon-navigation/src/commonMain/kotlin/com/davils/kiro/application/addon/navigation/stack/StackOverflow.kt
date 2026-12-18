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

package com.davils.kiro.application.addon.navigation.stack

/**
 * What a navigation does that would put more than [com.davils.kiro.application.addon.navigation.Limits.MAX_STACK_DEPTH]
 * entries on a stack.
 *
 * It applies to every stack of the navigation, those of the sections included, and to the navigations that add an
 * entry; a stack set as a whole with more routes than the limit is always denied.
 *
 * @since 1.0.0
 */
public enum class StackOverflow {
    /**
     * The navigation is denied with `STACK_FULL` and the stack stays as it is.
     *
     * @since 1.0.0
     */
    Refuse,

    /**
     * The oldest entries above the first are closed by force with
     * [com.davils.kiro.application.addon.navigation.guard.LeaveReason.Overflow], without asking their leave guards,
     * until the new entry fits; the first entry of the stack stays.
     *
     * @since 1.0.0
     */
    DropOldest,
}

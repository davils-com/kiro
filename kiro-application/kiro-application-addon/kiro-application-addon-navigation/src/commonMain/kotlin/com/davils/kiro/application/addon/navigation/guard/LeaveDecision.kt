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
 * The decision of a [LeaveGuard].
 *
 * @since 1.0.0
 */
public enum class LeaveDecision {
    /**
     * The entry may be closed.
     *
     * @since 1.0.0
     */
    Leave,

    /**
     * The entry stays open, and the request ends with `Blocked`.
     *
     * @since 1.0.0
     */
    Stay,
}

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

package com.davils.kiro.application.addon.instance

/**
 * Why a later start could not hand over to the running instance. The start then fails closed: it never becomes a
 * second running instance.
 *
 * @since 1.0.0
 */
public enum class HandoffFailure {
    /**
     * The lock that elects the running instance cannot be taken or checked, so it is not known whether one runs.
     *
     * @since 1.0.0
     */
    Unelectable,

    /**
     * Another instance holds the lock, but it did not answer within `handoffTimeout`.
     *
     * @since 1.0.0
     */
    Unreachable,

    /**
     * The running instance speaks another version of the protocol.
     *
     * @since 1.0.0
     */
    ProtocolMismatch,

    /**
     * The running instance refused what this start handed over.
     *
     * @since 1.0.0
     */
    Rejected,
}

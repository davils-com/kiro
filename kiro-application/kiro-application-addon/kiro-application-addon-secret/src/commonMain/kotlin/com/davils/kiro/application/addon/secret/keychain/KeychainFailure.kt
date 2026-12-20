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
package com.davils.kiro.application.addon.secret.keychain

/**
 * Why a [Keychain] did not do what it was asked.
 *
 * @since 1.0.0
 */
public enum class KeychainFailure {
    /**
     * The system has no keychain, such as a server without a desktop. Only this lets a new vault fall back to a
     * passphrase.
     *
     * @since 1.0.0
     */
    Absent,

    /**
     * The keychain is locked, and nobody unlocked it.
     *
     * @since 1.0.0
     */
    Locked,

    /**
     * The user or the system refused the access.
     *
     * @since 1.0.0
     */
    Denied,

    /**
     * The keychain is there but does not answer, or answers with an error.
     *
     * @since 1.0.0
     */
    Unavailable,
}

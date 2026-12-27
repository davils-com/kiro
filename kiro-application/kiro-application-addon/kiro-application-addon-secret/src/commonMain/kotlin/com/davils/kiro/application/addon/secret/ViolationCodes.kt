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
package com.davils.kiro.application.addon.secret

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of the description of the addon [Secrets]. Their values never change once released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * The time until the vault locks is out of range.
     *
     * @since 1.0.0
     */
    public val INVALID_LOCK_AFTER: ViolationCode = ViolationCode("kiro.application.secret.invalid-lock-after")

    /**
     * The time the start waits for the keychain is out of its range.
     *
     * @since 1.0.0
     */
    public val INVALID_OPEN_WITHIN: ViolationCode = ViolationCode("kiro.application.secret.invalid-open-within")

    /**
     * The shortest length of a passphrase is out of range.
     *
     * @since 1.0.0
     */
    public val INVALID_PASSPHRASE: ViolationCode = ViolationCode("kiro.application.secret.invalid-passphrase")

    /**
     * The name of the entries in the keychain is empty, too long or not printable.
     *
     * @since 1.0.0
     */
    public val INVALID_SERVICE: ViolationCode = ViolationCode("kiro.application.secret.invalid-service")

    /**
     * A keychain and a key service are both set.
     *
     * @since 1.0.0
     */
    public val AMBIGUOUS_PROTECTION: ViolationCode = ViolationCode("kiro.application.secret.ambiguous-protection")
}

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

package com.davils.kiro.ui.transfer

import com.davils.kore.core.validation.violation.ViolationCode

/**
 * The violation codes of a [com.davils.kiro.ui.transfer.content.TransferContent]. Their values never change once
 * released.
 *
 * @since 1.0.0
 */
public object ViolationCodes {
    /**
     * A content has nothing to transfer.
     *
     * @since 1.0.0
     */
    public val EMPTY: ViolationCode = ViolationCode("kiro.ui.transfer.empty")

    /**
     * A part of a content is larger than its limit in [Limits].
     *
     * @since 1.0.0
     */
    public val TOO_LARGE: ViolationCode = ViolationCode("kiro.ui.transfer.too-large")

    /**
     * A link is no absolute URI.
     *
     * @since 1.0.0
     */
    public val INVALID_LINK: ViolationCode = ViolationCode("kiro.ui.transfer.invalid-link")
}

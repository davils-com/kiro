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

package com.davils.kiro.ui.transfer.content

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.ViolationCodes
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.validation.report.ValidationException

/**
 * Creates a content to copy or to drag.
 *
 * @param block describes the forms of the content.
 * @return the content.
 * @throws ValidationException if the content is empty, breaks one of the [com.davils.kiro.ui.transfer.Limits] or has a
 * link that is no absolute URI.
 * @since 1.0.0
 */
public fun transferContent(block: TransferContentBuilder.() -> Unit): TransferContent {
    val builder = TransferContentBuilder()
    builder.block()
    return builder.build()
}

internal fun receivedContent(block: TransferContentBuilder.() -> Unit): Outcome<TransferContent?, TransferRefusal> {
    val builder = TransferContentBuilder()
    builder.block()
    val report = builder.validate()
    val codes = report.violations.map { violation -> violation.code }
    val isTooLarge = codes.any { code -> code != ViolationCodes.EMPTY }
    if (isTooLarge) return Outcome.Failure(TransferRefusal.TooLarge)
    val isFilled = codes.isEmpty()
    return Outcome.Success(builder.takeIf { isFilled }?.build())
}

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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.ContentFilter
import com.davils.kiro.platform.web.drive.internal.ScriptText
import com.davils.kiro.platform.web.drive.internal.remote.RemoteDialect
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kore.core.outcome.Outcome

internal object GtkDialect : RemoteDialect {
    override val here: String = ScriptText.HERE

    override val connect: String = GtkRelay.CONNECT

    override val relay: String = GtkRelay.SCRIPT

    override fun filterOf(policy: WebPolicy): String = ContentFilter.of(policy)

    override fun guardOf(policy: WebPolicy): String = ""

    override fun messageOf(text: String): String = text

    override fun evaluation(script: String): String = script

    override fun search(text: String, isBackward: Boolean): String = text

    override fun answerOf(isDone: Boolean, text: String): Outcome<String, WebFailure> {
        val failure = WebFailure(reason = WebFailureReason.ScriptFailed, detail = text)
        return Outcome.Success(text).takeIf { isDone } ?: Outcome.Failure(failure)
    }
}

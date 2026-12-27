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

package com.davils.kiro.platform.web.drive.internal.remote

import com.davils.kiro.platform.web.drive.internal.DriverEvent
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.page.WebDialogKind
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason

internal class RemoteListener(
    private val host: DriverHost,
    private val gate: RemoteGate,
    private val answers: RemoteAnswers,
    private val dialect: RemoteDialect,
    private val post: RemotePost,
) {
    private val files = RemoteFiles(host = host, post = post)

    val handlers: Map<RemoteEvent, (RemoteReader) -> Unit> = mapOf(
        RemoteEvent.Moved to { reader -> onMoved(reader.text()) },
        RemoteEvent.Renamed to { reader -> onRenamed(reader.text()) },
        RemoteEvent.Loaded to { reader -> host.onEvent(DriverEvent.Loaded(reader.text())) },
        RemoteEvent.Titled to { reader -> host.onEvent(DriverEvent.Titled(reader.text())) },
        RemoteEvent.Progressed to ::onProgress,
        RemoteEvent.Remembered to ::onHistory,
        RemoteEvent.Failed to { reader -> onFailed(failureOf(reader)) },
        RemoteEvent.Called to ::onCalled,
        RemoteEvent.Offered to ::onOffered,
        RemoteEvent.Asked to ::onAsked,
        RemoteEvent.Decide to ::onDecide,
        RemoteEvent.Wished to ::onWished,
        RemoteEvent.Wanted to ::onWanted,
        RemoteEvent.Evaluated to ::onEvaluated,
        RemoteEvent.Searched to ::onSearched,
    )

    fun failureOf(reader: RemoteReader): WebFailure {
        val reason = reasons.getOrElse(reader.byte()) { WebFailureReason.NotLoaded }
        val detail = reader.text()
        return WebFailure(reason = reason, detail = detail.ifEmpty { null })
    }

    fun onGone() {
        answers.onGone()
        files.onGone()
    }

    private fun onMoved(address: String) {
        gate.onMoved(address)
        files.onMoved(address)
        host.onEvent(DriverEvent.Moved(address))
    }

    private fun onRenamed(address: String) {
        gate.onRenamed(address)
        host.onEvent(DriverEvent.Renamed(address))
    }

    private fun onFailed(failure: WebFailure) {
        if (failure.reason == WebFailureReason.Crashed) answers.onGone()
        host.onEvent(DriverEvent.Failed(failure))
    }

    private fun onCalled(reader: RemoteReader) {
        val asking = gate.originOf(reader.text())
        val heard = reader.takeIf { host.hears(asking) }?.let { message -> dialect.messageOf(message.text()) }
        if (heard != null) host.onEvent(DriverEvent.Called(origin = asking, text = heard))
    }

    private fun onWished(reader: RemoteReader) {
        val id = reader.number()
        val wish = reader.byte()
        val isGranted = gate.grants(wish = wish, address = reader.text())
        answer(command = RemoteCommand.Granted, id = id, isAllowed = isGranted)
    }

    private fun onEvaluated(reader: RemoteReader) {
        val id = reader.number()
        val isDone = reader.flag()
        answers.onScript(id = id, answer = dialect.answerOf(isDone = isDone, text = reader.text()))
    }

    private fun onSearched(reader: RemoteReader) {
        val id = reader.number()
        answers.onSearch(id = id, isFound = reader.flag())
    }

    private fun onProgress(reader: RemoteReader) {
        val isLoading = reader.flag()
        host.onEvent(DriverEvent.Progressed(isLoading = isLoading, progress = reader.decimal().toFloat()))
    }

    private fun onHistory(reader: RemoteReader) {
        val hasPrevious = reader.flag()
        host.onEvent(DriverEvent.Remembered(hasPrevious = hasPrevious, hasNext = reader.flag()))
    }

    private fun onOffered(reader: RemoteReader) {
        val address = reader.text()
        val name = reader.text()
        if (reader.flag()) gate.onDownload(address)
        val path = address.substringBefore('?')
        host.onEvent(DriverEvent.Offered(address = address, name = name.ifEmpty { path }))
    }

    private fun onAsked(reader: RemoteReader) {
        val id = reader.number()
        val kind = kinds.getOrElse(reader.byte()) { WebDialogKind.Message }
        val asking = gate.askingOf(reader.text())
        val text = reader.text()
        val asked = DriverEvent.Asked(
            kind = kind,
            origin = asking,
            text = text,
            suggestion = reader.text(),
        ) { answer ->
            val message = RemoteMessage(RemoteCommand.Answered).number(id)
            post.tell(message.flag(answer != null).text(answer.orEmpty()))
        }
        host.onEvent(asked)
    }

    private fun onDecide(reader: RemoteReader) {
        val id = reader.number()
        val stage = RemoteStage.of(reader.byte())
        val flags = reader.byte()
        val address = reader.text()
        val isAllowed = gate.allows(address = address, stage = stage, flags = flags)
        if (isAllowed && stage != RemoteStage.Resource) files.onNavigation(address)
        answer(command = RemoteCommand.Decided, id = id, isAllowed = isAllowed)
    }

    private fun onWanted(reader: RemoteReader) {
        val id = reader.number()
        val address = reader.text().take(ADDRESS)
        if (gate.serves()) return files.onWanted(id = id, address = address)
        files.refuse(id)
    }

    private fun answer(command: RemoteCommand, id: Int, isAllowed: Boolean) {
        val message = RemoteMessage(command).number(id)
        post.tell(message.flag(isAllowed))
    }

    private companion object {
        const val ADDRESS: Int = 8_200
        val reasons: List<WebFailureReason> = listOf(
            WebFailureReason.NotLoaded,
            WebFailureReason.NotTrusted,
            WebFailureReason.Crashed,
            WebFailureReason.EngineMissing,
            WebFailureReason.Unsupported,
            WebFailureReason.NotAllowed,
        )
        val kinds: List<WebDialogKind> = listOf(WebDialogKind.Message, WebDialogKind.Question, WebDialogKind.Input)
    }
}

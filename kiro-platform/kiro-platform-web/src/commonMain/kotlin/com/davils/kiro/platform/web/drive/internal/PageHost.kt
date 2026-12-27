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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebAddress
import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kiro.platform.web.policy.WebPermission
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.concurrent.Volatile

internal class PageHost(
    override val options: WebOptions,
    dispatcher: CoroutineDispatcher,
    isNamingFrames: Boolean = false,
) : DriverHost {
    private val gate = NavigationGate(options.policy)
    private val journey = PageJourney()
    private val audience = MutableStateFlow<WebOrigin?>(null)

    @Volatile
    var onReply: (String, WebOrigin) -> Unit = { _, _ -> }

    override val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)
    val files: PageFiles = PageFiles(options = options, isNamingFrames = isNamingFrames)
    val state: MutableStateFlow<WebPageState> = MutableStateFlow(WebPageState())
    val events: MutableSharedFlow<WebEvent> = MutableSharedFlow(
        extraBufferCapacity = EVENTS,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    private val answers = Answers(bridge = options.bridge, scope = scope)
    private val dialogs = PageDialogs(scope) { dialog -> state.update { shown -> shown.asking(dialog) } }

    val listener: WebOrigin? get() = audience.value?.takeIf(gate::hears)

    val lost: WebAddress? get() = journey.lost

    fun enter(address: WebAddress): Boolean {
        val written = address.toString()
        val shown = state.value
        val isJump = shown.failure == null && PageJump.isInside(shown = shown.address, address = written)
        if (!isJump) journey.open(address)
        journey.ask(written)
        val isAllowed = allows(NavigationRequest(written))
        journey.ask(written.takeIf { isAllowed })
        if (isAllowed && !isJump) depart()
        return isAllowed
    }

    fun stay() {
        journey.stay()
        dialogs.stay()
    }

    fun refuse(failure: WebFailure) {
        journey.forget()
        fail(failure)
    }

    fun close() {
        scope.cancel()
        dialogs.dismiss()
        files.clear()
    }

    override fun allows(request: NavigationRequest): Boolean {
        val isOwn = journey.isOwn(request)
        val isJump = PageJump.isAsked(shown = state.value.address, request = request)
        val isAllowed = isJump || gate.allows(request = request, isOwn = isOwn)
        if (!isAllowed) refuse(request = request, isOwn = isOwn || journey.isNext(request))
        if (isAllowed && isOwn) journey.take(request)
        if (isAllowed && request.isNewWindow) offerWindow(request)
        val isGoing = isAllowed && !request.isNewWindow
        if (isGoing && !isJump) prepare(request)
        return isGoing
    }

    override fun hears(origin: WebOrigin?): Boolean = origin != null && gate.hears(origin)

    override fun grants(permission: WebPermission, origin: WebOrigin?): Boolean =
        origin != null && options.policy.grants(permission = permission, origin = origin)

    override fun onEvent(event: DriverEvent) {
        when (event) {
            is DriverEvent.Moved -> move(WebAddress.parse(event.address))
            is DriverEvent.Renamed -> rename(event.address)
            is DriverEvent.Strayed -> stray()
            is DriverEvent.Loaded -> finish(event.address)
            is DriverEvent.Titled -> state.update { shown -> shown.copy(title = PlainText.of(event.title)) }
            is DriverEvent.Progressed -> progress(event)
            is DriverEvent.Remembered -> remember(event)
            is DriverEvent.Failed -> lose(event.failure)
            is DriverEvent.Refused -> refuse(request = NavigationRequest(event.address), isOwn = true)
            is DriverEvent.Called -> answer(event)
            is DriverEvent.Offered -> offerFile(event)
            is DriverEvent.Asked -> dialogs.ask(event)
        }
    }

    override suspend fun serve(address: String, onFound: suspend (ServedFile) -> Unit) {
        files.serve(address = address, onFound = onFound)
    }

    private fun depart() {
        dialogs.leave()
        state.update { shown -> shown.copy(isLoading = true, progress = 0f, failure = null) }
    }

    private fun prepare(request: NavigationRequest) {
        if (!request.isMainFrame) return files.announce(request.address)
        files.expect(request.address)
        journey.head(request.address)
    }

    private fun lose(failure: WebFailure) {
        val isCrashed = failure.reason == WebFailureReason.Crashed
        if (isCrashed) journey.crash()
        if (isCrashed) dialogs.renew()
        if (!isCrashed) journey.fail()
        fail(failure)
    }

    private fun fail(failure: WebFailure) {
        dialogs.stay()
        state.update { shown -> shown.copy(isLoading = false, failure = failure) }
    }

    private fun arrive(page: String) {
        journey.arrive()
        dialogs.arrive(page)
        answers.renew()
    }

    private fun move(address: WebAddress?) {
        val isText = address?.origin == WebOrigin.Text
        val document = PageJump.documentOf(address?.toString().orEmpty())
        val origin = address?.origin
        arrive(document.takeIf { isText } ?: origin?.toString().orEmpty())
        audience.value = origin
        state.update { shown -> shown.copy(address = address, title = "", failure = null) }
    }

    private fun rename(written: String) {
        val address = WebAddress.parse(written) ?: return
        state.update { shown ->
            shown.takeIf { shown.address?.origin != address.origin } ?: shown.copy(address = address)
        }
    }

    private fun stray() {
        arrive("")
        audience.update { origin -> origin?.takeUnless { found -> found.scheme == WebOrigin.SCHEME } }
        state.update { shown -> shown.copy(address = null, title = "", isLoading = false, progress = 1f) }
    }

    private fun progress(event: DriverEvent.Progressed) {
        val progress = event.progress.takeUnless(Float::isNaN)?.coerceIn(minimumValue = 0f, maximumValue = 1f)
        if (journey.turnsBack(event.isLoading)) stay()
        state.update { shown -> shown.copy(isLoading = event.isLoading, progress = progress ?: shown.progress) }
    }

    private fun remember(event: DriverEvent.Remembered) {
        state.update { shown -> shown.copy(hasPrevious = event.hasPrevious, hasNext = event.hasNext) }
    }

    private fun refuse(request: NavigationRequest, isOwn: Boolean) {
        if (isOwn) lose(WebFailure(WebFailureReason.NotAllowed))
        val event = WebEvent.Blocked(
            address = request.address.take(ADDRESS),
            isPersonal = request.isPersonal,
            origin = request.source,
        )
        val _ = events.tryEmit(event)
    }

    private fun offerWindow(request: NavigationRequest) {
        val address = WebAddress.parse(request.address)?.takeIf { request.isPersonal } ?: return
        val _ = events.tryEmit(WebEvent.WindowRequested(address))
    }

    private fun offerFile(event: DriverEvent.Offered) {
        stay()
        val address = WebAddress.parse(event.address)?.takeIf(gate::offers) ?: return
        val name = PlainText.of(event.name.split('/', '\\').last())
        val _ = events.tryEmit(WebEvent.DownloadRequested(address = address, name = name))
    }

    private fun finish(address: String) {
        state.update { shown -> shown.copy(isLoading = false, progress = 1f) }
        val _ = WebAddress.parse(address)?.let { found -> events.tryEmit(WebEvent.Loaded(found)) }
    }

    private fun answer(event: DriverEvent.Called) {
        val origin = event.origin?.takeIf(gate::hears) ?: return
        val call = BridgeCall.parse(event.text) ?: return
        answers.take(origin = origin, call = call) { reply -> onReply(reply, origin) }
    }

    private companion object {
        const val EVENTS: Int = 64
        const val ADDRESS: Int = 8_192
    }
}

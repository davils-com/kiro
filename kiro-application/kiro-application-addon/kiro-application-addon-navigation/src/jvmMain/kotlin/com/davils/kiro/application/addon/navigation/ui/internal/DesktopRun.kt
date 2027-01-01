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

package com.davils.kiro.application.addon.navigation.ui.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.ApplicationScope
import com.davils.kaddon.core.HostOutcome
import com.davils.kaddon.core.StartFailure
import com.davils.kaddon.core.addon.AddonHandle
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.instance.Instance
import com.davils.kiro.application.addon.instance.InstanceState
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.Router
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.internal.KeptState
import com.davils.kiro.application.addon.navigation.ui.ApplicationDialog
import com.davils.kiro.application.addon.navigation.ui.ApplicationPart
import com.davils.kiro.application.addon.navigation.ui.ApplicationStart
import com.davils.kiro.application.addon.navigation.ui.DesktopInterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.InterfaceConfiguration
import com.davils.kiro.application.addon.navigation.ui.LocalApplication
import com.davils.kiro.application.addon.navigation.ui.StartScreen
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.kiro.application.core.Application
import com.davils.kiro.ui.core.ApplicationThemeProvider
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kiro.ui.window.application.QuitRequest
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.knot.shutdown.report.ShutdownReport
import com.davils.kore.core.failure.isolated
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.log
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark

private const val START_SCREEN: String = "start-screen"

private const val LOGGER: String = "start"

private val COMPOSING: Duration = 3.seconds

internal class DesktopRun(
    private val application: Application,
    private val configuration: InterfaceConfiguration,
    private val desktop: DesktopInterfaceConfiguration,
    private val main: WindowKind<*>,
    private val screen: StartScreen?,
    private val parts: Extensions<ApplicationPart>,
    private val dialogs: Extensions<ApplicationDialog>,
    private val kept: KeptState,
    private val activations: DesktopActivations = DesktopActivations(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val progress: WindowProgress = WindowProgress()
    private val dismissed: CompletableDeferred<Unit> = CompletableDeferred()
    private val requests: MutableList<QuitRequest> = CopyOnWriteArrayList()
    private var failure: StartFailure? by mutableStateOf(null)
    private var isOpen: Boolean by mutableStateOf(false)
    private var isStartShown: Boolean by mutableStateOf(screen != null)
    private var isRevealed: Boolean by mutableStateOf(screen == null)
    private val logger: Logger = application.logger.child(LOGGER)
    private var ended: Outcome<ShutdownReport, StartFailure>? = null

    val outcome: Outcome<ShutdownReport, StartFailure> get() = checkNotNull(ended) { "The application has not ended" }

    fun answer() {
        requests.forEach(QuitRequest::confirm)
    }

    @Composable
    fun ApplicationScope.Content() {
        val scope = rememberCoroutineScope()
        val inner = remember { OrderlyScope { stop(scope) } }
        val router = routerOf(application)
        val appearances by kept.appearances.values.collectAsState()
        val source = router?.appearance ?: appearances.firstOrNull()?.value
        val appearance = source?.run { value.collectAsState() }
        val settled = source?.run { settled.collectAsState() }
        val formats by application.formats.collectAsState()
        FormatsProvider(formats = formats) {
            configuration.Preferred(
                appearance = appearance?.value ?: Appearance(),
                themes = kept.themes,
                logger = application.logger,
            ) { theme, isAnswered ->
                ApplicationThemeProvider(theme = theme) {
                    CompositionLocalProvider(LocalApplication provides application) {
                        if (isOpen) router?.let { found -> inner.Running(found) }
                        screen?.takeIf { isStartShown }?.let { found ->
                            val isKnown = isAnswered && settled?.value != false
                            Settling(look = found.look, theme = theme, isKnown = isKnown) {
                                inner.Starting(found, scope)
                            }
                        }
                        inner.Asking()
                    }
                }
            }
        }
        LaunchedEffect(Unit) {
            ended = perform()
            exitApplication()
        }
    }

    @Composable
    private fun ApplicationScope.Asking() {
        val shown by dialogs.values.collectAsState()
        shown.forEach { dialog -> key(dialog.value) { with(dialog.value) { Content() } } }
    }

    @Composable
    private fun ApplicationScope.Starting(screen: StartScreen, scope: CoroutineScope) {
        val handles by application.host.handles.collectAsState()
        val states = handles.associate { handle -> handle.id to stateOf(handle) }
        val start = ApplicationStart(addons = states, failure = failure, onClose = { dismiss(scope) })
        with(screen) { Content(start) }
    }

    @Composable
    private fun ApplicationScope.Running(router: Router) {
        val scope = rememberCoroutineScope()
        val session = remember(router) {
            DesktopSessionImpl(application = application, router = router, main = main, scope = scope)
        }
        LaunchedEffect(session) {
            activations.follow(DesktopTarget(session = session, actions = desktop.actions, instance = ::instanceOf))
        }
        val windows = DesktopWindows(
            session = session,
            instance = ::instanceOf,
            configuration = configuration,
            desktop = desktop,
            progress = progress,
            isRevealed = isRevealed,
            onQuitRequest = { request -> requests += request },
        )
        with(windows) { Content() }
        val shown by parts.values.collectAsState()
        shown.forEach { part -> key(part.value) { with(part.value) { Content(session) } } }
    }

    private fun instanceOf(): InstanceState? = application.host.addons.find(Instance)

    private suspend fun perform(): Outcome<ShutdownReport, StartFailure> {
        val begun = application.host.timeSource.markNow()
        val started = withContext(dispatcher) { application.start() }
        val refusal = started.failureOrNull()
        if (refusal != null) return failed(refusal)
        return ran(begun = begun, isConcluded = started.getOrNull() is HostOutcome.Concluded)
    }

    private suspend fun ran(begun: TimeMark, isConcluded: Boolean): Outcome<ShutdownReport, StartFailure> {
        if (isConcluded) return concluded()
        if (isSettled()) open(begun)
        return Outcome.Success(application.shutdown.awaitTermination())
    }

    private suspend fun isSettled(): Boolean {
        val settling = screen?.settleDuration ?: Duration.ZERO
        if (settling <= Duration.ZERO) return true
        rest(settling)
        return !dismissed.isCompleted && !application.shutdown.isStarted
    }

    private suspend fun rest(settling: Duration) = coroutineScope {
        val resting = launch { delay(settling) }
        val closing = launch {
            dismissed.await()
            resting.cancel()
        }
        resting.join()
        closing.cancel()
    }

    private suspend fun open(begun: TimeMark) {
        isOpen = true
        if (isStartShown) handOver(begun)
    }

    private suspend fun concluded(): Outcome<ShutdownReport, StartFailure> {
        isStartShown = false
        return Outcome.Success(application.stop(ShutdownReason.Requested(source = START_SCREEN)))
    }

    private suspend fun failed(refusal: StartFailure): Outcome<ShutdownReport, StartFailure> {
        val isAwaited = isStartShown && !application.shutdown.isStarted
        if (isAwaited) {
            failure = refusal
            dismissed.await()
        }
        val _ = application.stop(ShutdownReason.Requested(source = START_SCREEN, exitCode = ExitCode.FAILURE))
        return Outcome.Failure(refusal)
    }

    private suspend fun handOver(begun: TimeMark) {
        val router = application.host.addons.find(Navigation)
        val windows = router?.run { windows.windows.value }.orEmpty()
        val composed = withTimeoutOrNull(COMPOSING) { progress.awaitComposed(windows) }
        if (composed == null) logged(LogLevel.Warn) { "The windows were not ready in time and show before they are" }
        val minimum = screen?.minimumDuration ?: Duration.ZERO
        delay(minimum - begun.elapsedNow())
        if (dismissed.isCompleted) return
        isRevealed = true
        isStartShown = false
        router?.let { found -> focusFirst(found.windows) }
    }

    private fun focusFirst(windows: WindowRouter) {
        val front = windows.focused.value ?: windows.windows.value.firstOrNull()
        val _ = front?.let(windows::focus)
    }

    private fun logged(level: LogLevel, event: () -> String) {
        val _ = isolated { logger.log(level) { event() } }
    }

    private fun dismiss(scope: CoroutineScope) {
        isStartShown = false
        val _ = dismissed.complete(Unit)
        stop(scope)
    }

    private fun stop(scope: CoroutineScope) {
        val _ = scope.launch { val _ = application.stop() }
    }
}

@Composable
private fun stateOf(handle: AddonHandle) = key(handle) {
    val state by handle.state.collectAsState()
    state
}

@Composable
private fun routerOf(application: Application): Router? {
    val host = application.host
    val handles by host.handles.collectAsState()
    val handle = handles.firstOrNull { found -> found.id == Navigation.id } ?: return null
    val state = stateOf(handle)
    return remember(handle, state) { host.addons.find(Navigation) }
}

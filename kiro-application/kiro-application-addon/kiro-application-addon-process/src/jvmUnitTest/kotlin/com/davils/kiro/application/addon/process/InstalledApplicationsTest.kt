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

package com.davils.kiro.application.addon.process

import com.davils.kaddon.core.HostState
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.process.fixture.named
import com.davils.kiro.application.addon.process.fixture.originOf
import com.davils.kiro.application.addon.process.fixture.withScope
import com.davils.kiro.application.core.ViolationCodes
import com.davils.kiro.application.core.kiro
import com.davils.knot.shutdown.ShutdownReason
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.knot.shutdown.process.Escalation
import com.davils.knot.shutdown.process.FatalErrorPolicy
import com.davils.knot.shutdown.process.ShutdownRuntime
import com.davils.knot.testing.ProcessExit
import com.davils.knot.testing.ProcessHalt
import com.davils.knot.testing.RecordingFailureSink
import com.davils.knot.testing.RecordingShutdownRuntime
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.validation.report.ValidationException
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlin.time.Duration.Companion.seconds

private const val BROKEN: String = "broken"

private const val HOOK: String = "knot-shutdown-studio"

class InstalledApplicationsTest : FunSpec({
    context("an application of the JVM") {
        test("is tied to the real process by default and gives it back when its description is refused or it ended") {
            withScope { scope ->
                val before = ShutdownRuntime.Platform.uncaughtHandler()
                shouldThrow<ValidationException> {
                    kiro(scope) {
                        named()
                        kaddon {
                            install(Process)
                            shutdown = null
                        }
                    }
                }
                ShutdownRuntime.Platform.uncaughtHandler() shouldBe before
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) }
                }
                ShutdownRuntime.Platform.uncaughtHandler() shouldNotBe before
                val _ = application.stop()
                val own = application.host.scope.coroutineContext.job
                own.join()
                ShutdownRuntime.Platform.uncaughtHandler() shouldBe before
            }
        }

        test("is tied to the real process with the options of its block") {
            withScope { scope ->
                val before = ShutdownRuntime.Platform.uncaughtHandler()
                val application = kiro(scope) {
                    named()
                    kaddon {
                        install(Process) {
                            jvm {
                                hasExitHook = false
                                escalation = Escalation.None
                            }
                        }
                    }
                }
                ShutdownRuntime.Platform.uncaughtHandler() shouldNotBe before
                application.stop().isClean shouldBe true
                ShutdownRuntime.Platform.uncaughtHandler() shouldBe before
            }
        }

        test("shuts down when the process ends") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                }
                application.start().failureOrNull() shouldBe null
                runtime.hookNames shouldContain HOOK
                runInterruptible { runtime.runHooks() }
                application.host.state.value shouldBe HostState.Stopped
                application.shutdown.awaitTermination().reason shouldBe ShutdownReason.ProcessExit
            }
        }

        test("reports an exception that no thread handled and keeps running") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val sink = RecordingFailureSink()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                    failure { sinks { sink("crashes", sink) } }
                }
                application.start().failureOrNull() shouldBe null
                runtime.crash(IllegalStateException(BROKEN), origin = "worker")
                application.failures.drain()
                val origin = sink.originOf()
                origin.subject shouldBe "worker"
                application.host.state.value shouldBe HostState.Running
                runtime.exits shouldBe emptyList()
                val _ = application.stop()
            }
        }

        test("ends the process with the fatal exit code once the report of a fatal failure was written") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val sink = RecordingFailureSink()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                    failure {
                        classify { fatal<IllegalStateException>() }
                        sinks { sink("crashes", sink) }
                    }
                }
                application.start().failureOrNull() shouldBe null
                runtime.crash(IllegalStateException(BROKEN))
                eventually(5.seconds) { runtime.exits shouldBe listOf(ExitCode.SOFTWARE) }
                sink.reports.size shouldBe 1
                application.host.state.value shouldBe HostState.Stopped
            }
        }

        test("ends the process after a fatal failure before the application started") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val _ = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                    failure { classify { fatal<IllegalStateException>() } }
                }
                runtime.crash(IllegalStateException(BROKEN))
                eventually(5.seconds) { runtime.exits shouldBe listOf(ExitCode.SOFTWARE) }
            }
        }

        test("gives the process back when it is unloaded and takes it again when it is loaded") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                }
                application.start().failureOrNull() shouldBe null
                application.host.unload(Process.id).failureOrNull() shouldBe null
                eventually(5.seconds) { runtime.hookNames shouldBe emptySet() }
                application.host.load(Process) { jvm(runtime) }.failureOrNull() shouldBe null
                runtime.hookNames shouldContain HOOK
                val _ = application.stop()
            }
        }

        test("halts the process when the shutdown hangs") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val started = CompletableDeferred<Unit>()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) { escalation = Escalation.Halt(after = 2.seconds) } } }
                    shutdown {
                        gracePeriod = 3.seconds
                        announce {
                            task("hang") {
                                action {
                                    started.complete(Unit)
                                    awaitCancellation()
                                }
                            }
                        }
                    }
                }
                val stopping = scope.launch { val _ = application.stop() }
                started.await()
                runtime.timerDelays shouldContain 5.seconds
                shouldThrow<ProcessHalt> { runtime.fireTimers() }
                runtime.halts shouldContain ExitCode.TIMED_OUT
                stopping.cancel()
            }
        }

        test("ends the process with the exit code of the shutdown when the application asks for it") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                }
                shouldThrow<ProcessExit> { application.exit() }
                runtime.exits shouldBe listOf(ExitCode.SUCCESS)
            }
        }

        test("ends the process after the shutdown ended and gave it back") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                }
                val _ = application.stop(ShutdownReason.Requested(exitCode = ExitCode.SOFTWARE))
                val own = application.host.scope.coroutineContext.job
                own.join()
                shouldThrow<ProcessExit> { application.exit() }
                runtime.exits shouldBe listOf(ExitCode.SOFTWARE)
                runtime.uncaughtHandler() shouldBe null
            }
        }

        test("ends the process with a failure after a start that failed") {
            withScope { scope ->
                val broken = createAddon<Unit>(id = "com.acme.broken") { start { error(BROKEN) } }
                val started = RecordingShutdownRuntime()
                val ran = RecordingShutdownRuntime()
                val first = kiro(scope) {
                    named()
                    kaddon {
                        install(Process) { jvm(started) }
                        install(broken)
                    }
                }
                val _ = first.start()
                shouldThrow<ProcessExit> { first.exit() }
                started.exits shouldBe listOf(ExitCode.FAILURE)
                val second = kiro(scope) {
                    named()
                    kaddon {
                        install(Process) { jvm(ran) }
                        install(broken)
                    }
                }
                val _ = second.run()
                shouldThrow<ProcessExit> { second.exit() }
                ran.exits shouldBe listOf(ExitCode.FAILURE)
            }
        }

        test("refuses to end the process before a failure is reported and releases the process again") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val refused = shouldThrow<ValidationException> {
                    kiro(scope) {
                        named()
                        kaddon { install(Process) { jvm(runtime) { fatalErrors = FatalErrorPolicy.Exit() } } }
                    }
                }
                val violation = refused.report.violations.single()
                violation.path.toString() shouldBe "addons[\"com.davils.kiro.process\"].fatalErrors"
                violation.code shouldBe ViolationCodes.RESERVED
                runtime.hookNames shouldBe emptySet()
                runtime.uncaughtHandler() shouldBe null
            }
        }

        test("reports a wrong escalation under its id") {
            withScope { scope ->
                val refused = shouldThrow<ValidationException> {
                    kiro(scope) {
                        named()
                        kaddon {
                            install(Process) {
                                jvm(RecordingShutdownRuntime()) { escalation = Escalation.Halt(after = 0.seconds) }
                            }
                        }
                    }
                }
                val violation = refused.report.violations.single()
                violation.path.toString() shouldBe "addons[\"com.davils.kiro.process\"].escalation"
            }
        }

        test("gives the process back once, however often it is asked to") {
            withScope { scope ->
                val runtime = RecordingShutdownRuntime()
                val application = kiro(scope) {
                    named()
                    kaddon { install(Process) { jvm(runtime) } }
                }
                val process = checkNotNull(application.process)
                process.release()
                process.release()
                runtime.hookNames shouldBe emptySet()
                runtime.uncaughtHandler() shouldBe null
                application.stop().isClean shouldBe true
            }
        }

        test("cannot end a process it is not tied to") {
            withScope { scope ->
                val application = kiro(scope) { named() }
                val refused = shouldThrow<IllegalStateException> { application.exit() }
                refused.message shouldBe "Only an application that installs Process ends its process"
                application.shutdown.isStarted shouldBe false
                val _ = application.stop()
            }
        }
    }
})

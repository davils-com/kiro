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

package com.davils.kiro.application.addon.config.crash

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.config.crash.internal.CrashReportConnector

/**
 * Keeps the crash reports of the application as files below `state://crashes/`, at most once: every failure that
 * reaches the failure handler, the fatal one that ends the application among them, with its type, its origin and its
 * stack trace, and with its message only when the application shows messages with `failureDetail`.
 *
 * The oldest reports are deleted beyond the limits of [block]. A report of a failure before the file system is open
 * waits for it.
 *
 * @param block describes how many reports are kept.
 * @since 1.0.0
 */
public fun ConfigBuilder.crashReports(block: CrashReportsBuilder.() -> Unit = {}) {
    val builder = CrashReportsBuilder()
    builder.block()
    connect(CrashReportConnector(builder.build()))
}

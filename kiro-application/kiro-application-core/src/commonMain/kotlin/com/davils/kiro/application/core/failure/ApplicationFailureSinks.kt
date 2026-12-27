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

package com.davils.kiro.application.core.failure

import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.knot.failure.sink.FailureSink

/**
 * The extension point through which addons keep the crash reports of an application, next to the sinks the application
 * declares in `failure { }`, such as `crashReports` of `kiro-application-addon-config`. It takes any number of sinks.
 *
 * The application declares it, so an addon that extends it is refused in a host that `kiro { }` did not describe. Every
 * sink gets every report from the moment the host is described, also before its addon started and, while the
 * application shuts down, after it stopped, so that the report of the failure that ended the application is kept too. A
 * report holds the messages of failures only when the application shows them with `failureDetail`.
 *
 * The sinks write at the same time and each has five seconds, so one that fails or hangs never keeps a report from the
 * others; the log names its addon and the failure handler counts the report as one that a sink did not keep.
 *
 * @since 1.0.0
 */
public val ApplicationFailureSinks: ExtensionPoint<FailureSink> =
    extensionPoint(name = "kiro.application.failure-sinks")

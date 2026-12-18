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

package com.davils.kiro.application.core.process

import com.davils.knot.failure.FailureHandler
import com.davils.knot.failure.FailureHandlerBuilder

/**
 * The tie of an application to its process, as a [ProcessProvider] made it.
 *
 * @since 1.0.0
 */
public interface ApplicationProcess {
    /**
     * Declares what a fatal failure does beyond the shutdown, such as ending the process. Without a declaration a fatal
     * failure runs the shutdown of the application, as it does without a tie.
     *
     * @param builder the description of the failure handler, after the block of the application ran.
     * @since 1.0.0
     */
    public fun endOnFatal(builder: FailureHandlerBuilder): Unit = Unit

    /**
     * Hands every failure of the process that no code handled to [failures] from now on, until [release].
     *
     * @param failures the failure handler of the application.
     * @since 1.0.0
     */
    public fun report(failures: FailureHandler)

    /**
     * Gives the process back. The application calls it once its shutdown ended or when its description is refused; a
     * second call changes nothing. What it throws is logged and never holds up the end of the application.
     *
     * @since 1.0.0
     */
    public fun release()
}

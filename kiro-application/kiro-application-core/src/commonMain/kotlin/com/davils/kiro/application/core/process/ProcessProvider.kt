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

/**
 * Ties an application to what it runs in, such as the process of the JVM or the window of a browser; the extension an
 * addon hands [ApplicationProcesses].
 *
 * @since 1.0.0
 */
public interface ProcessProvider {
    /**
     * Ties the application to its process, once. The application calls it as soon as its host is described, and while
     * an addon that brings the tie is loaded, before that addon starts.
     *
     * The description may still be refused afterwards; the application then calls [ApplicationProcess.release].
     *
     * @param context what the application offers.
     * @return the tie, which the application releases.
     * @throws com.davils.kore.core.validation.report.ValidationException if the tie is described wrongly; its
     *   violations join the report of the application under the addon.
     * @since 1.0.0
     */
    public fun bind(context: ProcessContext): ApplicationProcess
}

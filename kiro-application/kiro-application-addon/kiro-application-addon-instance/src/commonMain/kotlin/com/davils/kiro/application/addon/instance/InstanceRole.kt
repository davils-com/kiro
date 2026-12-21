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

package com.davils.kiro.application.addon.instance

/**
 * The part an instance of an application plays once the addon [Instance] started.
 *
 * @since 1.0.0
 */
public enum class InstanceRole {
    /**
     * This instance runs the application and takes what later starts hand over.
     *
     * @since 1.0.0
     */
    Primary,

    /**
     * Another instance runs the application; this one handed over to it. On the desktop it never gets here, because
     * its start ends after the handoff; in the browser it is a tab that another tab leads.
     *
     * @since 1.0.0
     */
    Secondary,
}

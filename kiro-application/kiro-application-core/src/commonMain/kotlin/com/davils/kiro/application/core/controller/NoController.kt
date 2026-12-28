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

package com.davils.kiro.application.core.controller

/**
 * Says that a page or a window has no controller, because it has neither a state nor anything the user can do.
 *
 * @since 1.0.0
 */
public object NoController : Controller<Unit>(initial = Unit) {
    /**
     * Shows the name.
     *
     * @return the name.
     * @since 1.0.0
     */
    override fun toString(): String = "NoController"
}

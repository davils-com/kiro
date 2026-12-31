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

package com.davils.kiro.ui.components.docking.style

/**
 * How far down the sidebar beside a dock area reaches.
 *
 * @since 1.0.0
 */
public enum class DockSidebarSpan {
    /**
     * The sidebar has the whole height, and the area with all of its stripes begins beside it.
     *
     * @since 1.0.0
     */
    Full,

    /**
     * The sidebar stands between the stripe at the start and the tabs, and the lower stripe has the whole width.
     *
     * @since 1.0.0
     */
    AboveStripe,
}

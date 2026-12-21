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

package com.davils.kiro.ui.components.status

/**
 * The tone of a [Status], which decides its color.
 *
 * The tones are open: implement this interface for a tone of your own and resolve it in your [StatusStyles].
 *
 * @since 1.0.0
 */
public interface StatusTone {
    /**
     * A state without a meaning of its own, in a quiet color.
     *
     * @since 1.0.0
     */
    public data object Neutral : StatusTone

    /**
     * A state that informs, in the info color.
     *
     * @since 1.0.0
     */
    public data object Info : StatusTone

    /**
     * A state that is well, in the success color.
     *
     * @since 1.0.0
     */
    public data object Success : StatusTone

    /**
     * A state that needs attention, in the warning color.
     *
     * @since 1.0.0
     */
    public data object Warning : StatusTone

    /**
     * A state that failed, in the critical color.
     *
     * @since 1.0.0
     */
    public data object Critical : StatusTone
}

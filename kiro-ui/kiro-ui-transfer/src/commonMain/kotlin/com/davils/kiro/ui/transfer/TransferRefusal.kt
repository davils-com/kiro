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

package com.davils.kiro.ui.transfer

/**
 * Why something that came from outside was not taken.
 *
 * @since 1.0.0
 */
public enum class TransferRefusal {
    /**
     * It is larger than its limit.
     *
     * @since 1.0.0
     */
    TooLarge,

    /**
     * Its source did not hand it over, such as a program that ended or a file that is gone.
     *
     * @since 1.0.0
     */
    Unreadable,
}

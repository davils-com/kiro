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
package com.davils.kiro.application.core.data

import com.davils.kiro.application.core.domain.DomainModel

/**
 * Turns what a [DataSource] delivers into what the application works with, for data that is only read.
 *
 * @param T the class of the data.
 * @param D the class of the model.
 * @since 1.0.0
 */
public interface ToDomainMapper<in T : DataTransferObject, out D : DomainModel> {
    /**
     * Makes the model of [dto].
     *
     * @param dto the data.
     * @return the model.
     * @since 1.0.0
     */
    public fun toDomain(dto: T): D
}

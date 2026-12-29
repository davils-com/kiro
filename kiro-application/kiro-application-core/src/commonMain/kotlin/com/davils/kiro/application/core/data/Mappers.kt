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
 * Makes the models of [dtos], in the same order.
 *
 * @param T the class of the data.
 * @param D the class of the models.
 * @param dtos the data.
 * @return the models.
 * @since 1.0.0
 */
public fun <T : DataTransferObject, D : DomainModel> ToDomainMapper<T, D>.toDomainList(dtos: Iterable<T>): List<D> =
    dtos.map(::toDomain)

/**
 * Makes the data of [models], in the same order.
 *
 * @param D the class of the models.
 * @param T the class of the data.
 * @param models the models.
 * @return the data.
 * @since 1.0.0
 */
public fun <D : DomainModel, T : DataTransferObject> ToDtoMapper<D, T>.toDtoList(models: Iterable<D>): List<T> =
    models.map(::toDto)

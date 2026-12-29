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
 * Turns the data of a [DataSource] into a model and back. A model that went to its data and back again is the same.
 *
 * Data that goes one way only has a [ToDomainMapper] or a [ToDtoMapper] instead, so that nobody has to invent the
 * other way.
 *
 * @param D the class of the model.
 * @param T the class of the data.
 * @since 1.0.0
 */
public interface Mapper<D : DomainModel, T : DataTransferObject> :
    ToDomainMapper<T, D>,
    ToDtoMapper<D, T>

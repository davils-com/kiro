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

package com.davils.kiro.platform.web.engine

import com.davils.kiro.platform.web.bridge.WebBridge
import com.davils.kiro.platform.web.policy.WebPolicy
import com.davils.kiro.platform.web.resource.WebResources

/**
 * What a page may do and what the application offers it.
 *
 * @property policy what the page may do.
 * @property resources the files the application brings along for [Application][com.davils.kiro.platform.web.address.WebOrigin.Application].
 * @property bridge what the page can ask the application.
 * @since 1.0.0
 */
public class WebOptions(
    public val policy: WebPolicy = WebPolicy.Default,
    public val resources: WebResources = WebResources { null },
    public val bridge: WebBridge = WebBridge.None,
) {
    override fun toString(): String = "WebOptions(policy=$policy, bridge=$bridge)"
}

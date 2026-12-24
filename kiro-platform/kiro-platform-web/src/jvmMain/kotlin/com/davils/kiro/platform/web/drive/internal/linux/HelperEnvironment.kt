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

package com.davils.kiro.platform.web.drive.internal.linux

internal object HelperEnvironment {
    private val names: Set<String> = setOf(
        "DISPLAY",
        "FONTCONFIG_FILE",
        "FONTCONFIG_PATH",
        "HOME",
        "LANG",
        "LANGUAGE",
        "LD_LIBRARY_PATH",
        "LOGNAME",
        "PATH",
        "SSL_CERT_DIR",
        "SSL_CERT_FILE",
        "TMPDIR",
        "TZ",
        "TZDIR",
        "USER",
        "WAYLAND_DISPLAY",
        "XAUTHORITY",
    )
    private val starts: List<String> = listOf(
        "DBUS_",
        "DRI_",
        "EGL_",
        "GALLIUM_",
        "GBM_",
        "GIO_",
        "GSETTINGS_",
        "GST_",
        "LC_",
        "LIBGL_",
        "LIBVA_",
        "MESA_",
        "PIPEWIRE_",
        "PULSE_",
        "VDPAU_",
        "XDG_",
        "__EGL_",
        "__GLX_",
        "__NV_",
    )
    private val proxies: Set<String> = setOf("all_proxy", "ftp_proxy", "http_proxy", "https_proxy", "no_proxy")

    fun isKnown(name: String): Boolean = name in names || name.lowercase() in proxies || starts.any(name::startsWith)
}

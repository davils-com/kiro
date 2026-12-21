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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The numbers of the messages and parameters Kiro answers, from `winuser.h` and `wtsapi32.h`.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object WindowsMessages {
    /**
     * `WM_QUERYENDSESSION`, a broadcast: the session is asked to end.
     *
     * @since 1.0.0
     */
    public const val QUERY_END_SESSION: Int = 0x0011

    /**
     * `WM_ENDSESSION`, a broadcast: whether the session ends.
     *
     * @since 1.0.0
     */
    public const val END_SESSION: Int = 0x0016

    /**
     * `WM_SETTINGCHANGE`, a broadcast: a setting such as the locale changed.
     *
     * @since 1.0.0
     */
    public const val SETTING_CHANGE: Int = 0x001A

    /**
     * `WM_TIMECHANGE`, a broadcast: the clock or the time zone changed.
     *
     * @since 1.0.0
     */
    public const val TIME_CHANGE: Int = 0x001E

    /**
     * `WM_POWERBROADCAST`: a change of the power, sent to a window that follows suspend and resume.
     *
     * @since 1.0.0
     */
    public const val POWER_BROADCAST: Int = 0x0218

    /**
     * `WM_WTSSESSION_CHANGE`: a change of the session, sent to a window that follows the sessions.
     *
     * @since 1.0.0
     */
    public const val WTS_SESSION_CHANGE: Int = 0x02B1

    /**
     * `PBT_APMSUSPEND` in the first parameter of [POWER_BROADCAST]: the system goes to sleep.
     *
     * @since 1.0.0
     */
    public const val POWER_SUSPEND: Int = 0x0004

    /**
     * `PBT_APMRESUMESUSPEND`: the system woke up through a person.
     *
     * @since 1.0.0
     */
    public const val POWER_RESUME_SUSPEND: Int = 0x0007

    /**
     * `PBT_APMRESUMEAUTOMATIC`: the system woke up.
     *
     * @since 1.0.0
     */
    public const val POWER_RESUME_AUTOMATIC: Int = 0x0012

    /**
     * `WTS_CONSOLE_CONNECT` in the first parameter of [WTS_SESSION_CHANGE].
     *
     * @since 1.0.0
     */
    public const val SESSION_CONSOLE_CONNECT: Int = 0x1

    /**
     * `WTS_CONSOLE_DISCONNECT`.
     *
     * @since 1.0.0
     */
    public const val SESSION_CONSOLE_DISCONNECT: Int = 0x2

    /**
     * `WTS_REMOTE_CONNECT`.
     *
     * @since 1.0.0
     */
    public const val SESSION_REMOTE_CONNECT: Int = 0x3

    /**
     * `WTS_REMOTE_DISCONNECT`.
     *
     * @since 1.0.0
     */
    public const val SESSION_REMOTE_DISCONNECT: Int = 0x4

    /**
     * `WTS_SESSION_LOGON`.
     *
     * @since 1.0.0
     */
    public const val SESSION_LOGON: Int = 0x5

    /**
     * `WTS_SESSION_LOGOFF`.
     *
     * @since 1.0.0
     */
    public const val SESSION_LOGOFF: Int = 0x6

    /**
     * `WTS_SESSION_LOCK`: the session was locked.
     *
     * @since 1.0.0
     */
    public const val SESSION_LOCK: Int = 0x7

    /**
     * `WTS_SESSION_UNLOCK`: the session was unlocked.
     *
     * @since 1.0.0
     */
    public const val SESSION_UNLOCK: Int = 0x8

    /**
     * `ENDSESSION_CLOSEAPP` in the second parameter of [QUERY_END_SESSION] and [END_SESSION].
     *
     * @since 1.0.0
     */
    public const val END_SESSION_CLOSE_APP: Int = 0x00000001

    /**
     * `ENDSESSION_CRITICAL`: the session ends whatever the application answers.
     *
     * @since 1.0.0
     */
    public const val END_SESSION_CRITICAL: Int = 0x40000000

    /**
     * `ENDSESSION_LOGOFF`: the user logs off.
     *
     * @since 1.0.0
     */
    public const val END_SESSION_LOGOFF: Int = Int.MIN_VALUE

    /**
     * `ASFW_ANY` for [WindowsSystem.allowForeground]: every process may take the foreground.
     *
     * @since 1.0.0
     */
    public const val ANY_PROCESS: Int = -1
}

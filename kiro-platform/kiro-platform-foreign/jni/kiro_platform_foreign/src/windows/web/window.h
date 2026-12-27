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

#pragma once

#include <windows.h>

#include <functional>

namespace kiro::web {

struct Area {
    double left = 0;
    double top = 0;
    double width = 0;
    double height = 0;
};

class Window {
public:
    Window(std::function<void()> onChange, std::function<void()> onGone);
    ~Window();
    Window(const Window&) = delete;
    Window(Window&&) = delete;
    Window& operator=(const Window&) = delete;
    Window& operator=(Window&&) = delete;

    [[nodiscard]] HWND handle() const;
    [[nodiscard]] bool attach(HWND wanted);
    void detach();
    void place(const Area& bounds, const Area& clip);
    [[nodiscard]] bool isShown() const;
    [[nodiscard]] RECT page() const;
    void release() const;

private:
    static LRESULT CALLBACK onMessage(HWND window, UINT message, WPARAM word, LPARAM data);
    static void CALLBACK onEvent(HWINEVENTHOOK hook, DWORD event, HWND window, LONG object, LONG child, DWORD thread,
                                 DWORD time);

    [[nodiscard]] static ATOM kind();
    [[nodiscard]] double scale() const;
    void follow();
    void forget();
    void settle();

    std::function<void()> onChange;
    std::function<void()> onGone;
    HWND window = nullptr;
    HWND parent = nullptr;
    HWND top = nullptr;
    HWINEVENTHOOK hook = nullptr;
    Area bounds;
    Area clip;
    RECT shown{};
    bool isClosing = false;
};

}

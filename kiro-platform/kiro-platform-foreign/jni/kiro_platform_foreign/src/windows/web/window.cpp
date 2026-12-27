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

#include "window.h"

#include "base/com.h"

#include <cmath>
#include <utility>

namespace kiro::web {

namespace {

constexpr double POINTS = 96;
constexpr double FARTHEST = 100'000;

Window*& current() {
    thread_local Window* known = nullptr;
    return known;
}

HINSTANCE library() {
    HMODULE module = nullptr;
    DWORD const flags = GET_MODULE_HANDLE_EX_FLAG_FROM_ADDRESS | GET_MODULE_HANDLE_EX_FLAG_UNCHANGED_REFCOUNT;
    GetModuleHandleExW(flags, reinterpret_cast<LPCWSTR>(&library), &module);
    return module;
}

LONG pixels(double length, double scale) {
    double const wanted = std::round(length * scale);
    double const kept = std::fmax(-FARTHEST, std::fmin(FARTHEST, wanted));
    return static_cast<LONG>(kept);
}

RECT pixels(const Area& area, double scale) {
    return {
        .left = pixels(area.left, scale),
        .top = pixels(area.top, scale),
        .right = pixels(area.left + area.width, scale),
        .bottom = pixels(area.top + area.height, scale),
    };
}

}

ATOM Window::kind() {
    static ATOM const registered = [] {
        WNDCLASSEXW description{};
        description.cbSize = sizeof(description);
        description.lpfnWndProc = &Window::onMessage;
        description.hInstance = library();
        description.lpszClassName = L"KiroWebPage";
        return RegisterClassExW(&description);
    }();
    return registered;
}

Window::Window(std::function<void()> onChange, std::function<void()> onGone)
    : onChange(std::move(onChange)), onGone(std::move(onGone)) {
    current() = this;
    DWORD const style = WS_POPUP | WS_CLIPSIBLINGS | WS_CLIPCHILDREN;
    window = CreateWindowExW(WS_EX_TOOLWINDOW, MAKEINTATOM(kind()), L"", style, 0, 0, 0, 0, nullptr, nullptr, library(),
                             nullptr);
    if (window == nullptr) {
        current() = nullptr;
        throw Broken(HRESULT_FROM_WIN32(GetLastError()));
    }
}

Window::~Window() {
    isClosing = true;
    forget();
    if (window != nullptr) {
        DestroyWindow(window);
    }
    current() = nullptr;
}

HWND Window::handle() const {
    return window;
}

double Window::scale() const {
    UINT const dots = GetDpiForWindow(parent != nullptr ? parent : window);
    return dots == 0 ? 1 : dots / POINTS;
}

bool Window::attach(HWND wanted) {
    if (wanted == parent) {
        return true;
    }
    DWORD owner = 0;
    GetWindowThreadProcessId(wanted, &owner);
    if (!IsWindow(wanted) || owner != GetCurrentProcessId()) {
        return false;
    }
    detach();
    SetWindowLongPtrW(window, GWL_STYLE, WS_CHILD | WS_CLIPSIBLINGS | WS_CLIPCHILDREN);
    if (SetParent(window, wanted) == nullptr) {
        return false;
    }
    parent = wanted;
    follow();
    settle();
    return true;
}

void Window::detach() {
    if (parent == nullptr) {
        return;
    }
    release();
    forget();
    ShowWindow(window, SW_HIDE);
    SetParent(window, nullptr);
    SetWindowLongPtrW(window, GWL_STYLE, WS_POPUP | WS_CLIPSIBLINGS | WS_CLIPCHILDREN);
    parent = nullptr;
    onChange();
}

void Window::follow() {
    top = GetAncestor(parent, GA_ROOT);
    DWORD process = 0;
    DWORD const thread = GetWindowThreadProcessId(top, &process);
    hook = SetWinEventHook(EVENT_OBJECT_LOCATIONCHANGE, EVENT_OBJECT_LOCATIONCHANGE, nullptr, &Window::onEvent, process,
                           thread, WINEVENT_OUTOFCONTEXT);
}

void Window::forget() {
    if (hook != nullptr) {
        UnhookWinEvent(hook);
    }
    hook = nullptr;
    top = nullptr;
}

void Window::place(const Area& wantedBounds, const Area& wantedClip) {
    bounds = wantedBounds;
    clip = wantedClip;
    settle();
}

void Window::settle() {
    if (parent == nullptr) {
        return;
    }
    shown = pixels(clip, scale());
    UINT const visibility = isShown() ? SWP_SHOWWINDOW : SWP_HIDEWINDOW;
    if (!isShown()) {
        release();
    }
    SetWindowPos(window, HWND_TOP, shown.left, shown.top, shown.right - shown.left, shown.bottom - shown.top,
                 SWP_NOACTIVATE | visibility);
    onChange();
}

bool Window::isShown() const {
    return parent != nullptr && shown.right > shown.left && shown.bottom > shown.top;
}

RECT Window::page() const {
    RECT area = pixels(bounds, scale());
    OffsetRect(&area, -shown.left, -shown.top);
    return area;
}

void Window::release() const {
    auto* const focused = GetFocus();
    if (parent != nullptr && focused != nullptr && (focused == window || IsChild(window, focused))) {
        SetFocus(parent);
    }
}

LRESULT CALLBACK Window::onMessage(HWND window, UINT message, WPARAM word, LPARAM data) {
    Window* const self = current();
    bool const isOwn = self != nullptr && self->window == window;
    if (isOwn && message == WM_DPICHANGED_AFTERPARENT) {
        self->settle();
        return 0;
    }
    if (isOwn && message == WM_NCDESTROY) {
        self->window = nullptr;
        self->parent = nullptr;
        self->forget();
        if (!self->isClosing) {
            self->onGone();
        }
    }
    return DefWindowProcW(window, message, word, data);
}

void CALLBACK Window::onEvent(HWINEVENTHOOK hook, DWORD event, HWND window, LONG object, LONG child, DWORD thread,
                              DWORD time) {
    static_cast<void>(hook);
    static_cast<void>(event);
    static_cast<void>(child);
    static_cast<void>(thread);
    static_cast<void>(time);
    Window const* const self = current();
    if (self != nullptr && window == self->top && object == OBJID_WINDOW) {
        self->onChange();
    }
}

}

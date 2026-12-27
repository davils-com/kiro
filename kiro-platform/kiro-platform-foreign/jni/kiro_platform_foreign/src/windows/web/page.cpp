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

#include "page.h"

#include "browser.h"

#include <array>
#include <chrono>
#include <thread>

namespace kiro::web {

namespace {

constexpr std::chrono::seconds FAREWELL(5);
constexpr DWORD STEP = 100;

class Apartment {
public:
    Apartment() {
        must(CoInitializeEx(nullptr, COINIT_APARTMENTTHREADED | COINIT_DISABLE_OLE1DDE));
    }
    ~Apartment() {
        CoUninitialize();
    }
    Apartment(const Apartment&) = delete;
    Apartment(Apartment&&) = delete;
    Apartment& operator=(const Apartment&) = delete;
    Apartment& operator=(Apartment&&) = delete;
};

bool pump() {
    MSG message{};
    if (PeekMessageW(&message, nullptr, 0, 0, PM_REMOVE) == FALSE) {
        return false;
    }
    TranslateMessage(&message);
    DispatchMessageW(&message);
    return true;
}

void leave(Browser& browser) {
    browser.close();
    auto const end = std::chrono::steady_clock::now() + FAREWELL;
    while (!browser.isGone() && std::chrono::steady_clock::now() < end) {
        if (!pump()) {
            MsgWaitForMultipleObjectsEx(0, nullptr, STEP, QS_ALLINPUT, MWMO_INPUTAVAILABLE);
        }
    }
    browser.clean();
}

}

Page::Page() : line(inbox, outbox), wake(CreateEventW(nullptr, FALSE, FALSE, nullptr)) {
    if (!wake) {
        throw Broken(HRESULT_FROM_WIN32(GetLastError()));
    }
}

void Page::start() {
    std::thread([self = shared_from_this()] { self->run(); }).detach();
}

bool Page::send(std::span<const std::byte> message) {
    Reader reader(message);
    std::uint32_t const size = reader.number();
    bool const isWhole = message.size() == size + sizeof(size);
    if (!isWhole || size == 0 || size > LARGEST_MESSAGE) {
        return false;
    }
    auto const content = message.subspan(sizeof(size));
    bool const isKept = inbox.push(Bytes(content.begin(), content.end()));
    SetEvent(wake.get());
    return isKept;
}

std::optional<Bytes> Page::receive() {
    auto message = outbox.take();
    if (!message) {
        end.wait();
    }
    return message;
}

void Page::close() {
    inbox.close();
    outbox.close();
    SetEvent(wake.get());
}

void Page::run() {
    Browser browser(line);
    try {
        Apartment const apartment;
        live(browser);
    } catch (...) {
        inbox.close();
    }
    outbox.close();
    end.count_down();
}

void Page::live(Browser& browser) {
    std::array<HANDLE, 1> const woken{wake.get()};
    try {
        while (!inbox.isClosed()) {
            obey(browser);
            if (!pump()) {
                DWORD const patience = inbox.isClosed() ? 0 : INFINITE;
                MsgWaitForMultipleObjectsEx(static_cast<DWORD>(woken.size()), woken.data(), patience, QS_ALLINPUT,
                                            MWMO_INPUTAVAILABLE);
            }
        }
    } catch (...) {
        inbox.close();
    }
    leave(browser);
}

void Page::obey(Browser& browser) {
    while (auto const message = inbox.poll()) {
        Reader reader(*message);
        if (!browser.run(reader)) {
            inbox.close();
        }
    }
}

}

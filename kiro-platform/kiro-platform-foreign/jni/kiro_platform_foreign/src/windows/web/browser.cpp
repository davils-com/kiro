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

#include "browser.h"

#include <WebView2EnvironmentOptions.h>
#include <algorithm>
#include <array>
#include <bit>
#include <cmath>
#include <utility>

namespace kiro::web {

namespace {

constexpr std::uint32_t SCRIPT = 1;
constexpr std::uint32_t INSPECTABLE = 2;
constexpr double LARGEST_ZOOM = 32;
constexpr const wchar_t* OLDEST = L"125.0.2535.41";
constexpr std::uint32_t MOST_KEYS = 256;
constexpr auto HELD = std::to_array<std::pair<int, std::uint32_t>>({
    {VK_SHIFT, 1},
    {VK_CONTROL, 2},
    {VK_MENU, 4},
    {VK_LWIN, 8},
    {VK_RWIN, 8},
});
constexpr const wchar_t* SCHEME = L"kiro";

BOOL toBool(bool value) {
    return value ? TRUE : FALSE;
}

ComPtr<ICoreWebView2EnvironmentOptions> optionsOf(const std::wstring& arguments) {
    auto const options = Microsoft::WRL::Make<CoreWebView2EnvironmentOptions>();
    auto const scheme = Microsoft::WRL::Make<CoreWebView2CustomSchemeRegistration>(SCHEME);
    if (!options || !scheme) {
        throw Broken(E_OUTOFMEMORY);
    }
    must(scheme->put_TreatAsSecure(TRUE));
    must(scheme->put_HasAuthorityComponent(TRUE));
    std::array<ICoreWebView2CustomSchemeRegistration*, 1> schemes{scheme.Get()};
    must(options->SetCustomSchemeRegistrations(static_cast<UINT32>(schemes.size()), schemes.data()));
    must(options->put_AdditionalBrowserArguments(arguments.c_str()));
    must(options->put_TargetCompatibleBrowserVersion(OLDEST));
    must(options->put_ExclusiveUserDataFolderAccess(TRUE));
    must(options->put_IsCustomCrashReportingEnabled(TRUE));
    ComPtr<ICoreWebView2EnvironmentOptions> made;
    must(options.As(&made));
    return made;
}

Failure failureOf(HRESULT result) {
    std::array const taken{
        HRESULT_FROM_WIN32(ERROR_INVALID_STATE),
        HRESULT_FROM_WIN32(ERROR_BUSY),
        HRESULT_FROM_WIN32(ERROR_SHARING_VIOLATION),
    };
    std::array const missing{
        HRESULT_FROM_WIN32(ERROR_FILE_NOT_FOUND),
        HRESULT_FROM_WIN32(ERROR_PRODUCT_UNINSTALLED),
        HRESULT_FROM_WIN32(ERROR_NOT_SUPPORTED),
        REGDB_E_CLASSNOTREG,
        E_NOINTERFACE,
        E_NOTIMPL,
    };
    if (std::ranges::find(taken, result) != taken.end()) {
        return Failure::InUse;
    }
    return std::ranges::find(missing, result) != missing.end() ? Failure::Broken : Failure::Crashed;
}

std::uint32_t held() {
    std::uint32_t mask = 0;
    for (auto const& [key, value] : HELD) {
        mask |= GetKeyState(key) < 0 ? value : 0;
    }
    return mask;
}

Area areaOf(Reader& reader) {
    double const left = reader.decimal();
    double const top = reader.decimal();
    double const width = reader.decimal();
    return {.left = left, .top = top, .width = width, .height = reader.decimal()};
}

}

Browser::Browser(Line& line) : line(line), content(line), navigation(line), prompts(line) {}

const std::unordered_map<Command, Browser::Action>& Browser::actions() {
    static const std::unordered_map<Command, Action> known{
        {Command::Open, &Browser::open},         {Command::Load, &Browser::load},
        {Command::Reload, &Browser::reload},     {Command::Stop, &Browser::stop},
        {Command::Move, &Browser::move},         {Command::Zoom, &Browser::zoom},
        {Command::Print, &Browser::print},       {Command::Send, &Browser::send},
        {Command::Evaluate, &Browser::evaluate}, {Command::Find, &Browser::find},
        {Command::Focus, &Browser::focus},       {Command::Decided, &Browser::decided},
        {Command::Answered, &Browser::answered}, {Command::Served, &Browser::served},
        {Command::Granted, &Browser::granted},   {Command::Attach, &Browser::attach},
        {Command::Place, &Browser::place},       {Command::Keep, &Browser::keep},
    };
    return known;
}

template <class Interface, class Function> ComPtr<Interface> Browser::awaited(Function function) {
    awaiting += 1;
    return handle<Interface>([this, function](auto... args) {
        awaiting -= 1;
        function(args...);
    });
}

bool Browser::run(Reader& reader) {
    auto const command = static_cast<Command>(reader.byte());
    auto const action = actions().find(command);
    if (action == actions().end()) {
        return false;
    }
    bool const isFirst = !window;
    if (isFirst != (command == Command::Open)) {
        return false;
    }
    if (!isFirst && !isReady) {
        return true;
    }
    try {
        (this->*action->second)(reader);
    } catch (const Broken& problem) {
        if (isFirst) {
            fail(problem.code());
        }
    }
    return true;
}

void Browser::fail(HRESULT result) {
    line.fail(failureOf(result), "WebView2 result " + std::to_string(result));
}

void Browser::open(Reader& reader) {
    flags = reader.number();
    std::string_view const stored = reader.text();
    std::wstring const arguments = toWide(reader.text());
    script = toWide(reader.text());
    bool const isRelayed = !reader.text().empty();
    window = std::make_unique<Window>([this] { onChange(); }, [this] { line.end(); });
    if (isRelayed || !reader.isDone()) {
        throw Broken(E_INVALIDARG);
    }
    try {
        folder.emplace(stored);
    } catch (const Broken& problem) {
        line.fail(Failure::NotLoaded, "The folder of the profile: Windows result " + std::to_string(problem.code()));
        return;
    }
    create(arguments, folder->path());
}

void Browser::create(const std::wstring& arguments, const std::filesystem::path& place) {
    auto const options = optionsOf(arguments);
    auto const done = awaited<ICoreWebView2CreateCoreWebView2EnvironmentCompletedHandler>(
        [this](HRESULT result, ICoreWebView2Environment* created) { onEnvironment(result, created); });
    HRESULT const result = CreateCoreWebView2EnvironmentWithOptions(nullptr, place.c_str(), options.Get(), done.Get());
    awaiting -= FAILED(result) ? 1 : 0;
    must(result);
}

void Browser::onEnvironment(HRESULT result, ICoreWebView2Environment* created) {
    if (isClosed) {
        return;
    }
    try {
        must(result);
        environment = created;
        listen<ICoreWebView2BrowserProcessExitedEventHandler>(
            as<ICoreWebView2Environment5>(environment).Get(), &ICoreWebView2Environment5::add_BrowserProcessExited,
            [this](ICoreWebView2Environment*, ICoreWebView2BrowserProcessExitedEventArgs*) { isRunning = false; });
        auto const maker = as<ICoreWebView2Environment10>(environment);
        ComPtr<ICoreWebView2ControllerOptions> options;
        must(maker->CreateCoreWebView2ControllerOptions(&options));
        must(options->put_IsInPrivateModeEnabled(toBool(!folder || folder->isTemporary())));
        auto const done = awaited<ICoreWebView2CreateCoreWebView2ControllerCompletedHandler>(
            [this](HRESULT outcome, ICoreWebView2Controller* made) { onController(outcome, made); });
        HRESULT const asked =
            maker->CreateCoreWebView2ControllerWithOptions(window->handle(), options.Get(), done.Get());
        awaiting -= FAILED(asked) ? 1 : 0;
        must(asked);
    } catch (const Broken& problem) {
        fail(problem.code());
    }
}

void Browser::onController(HRESULT result, ICoreWebView2Controller* created) {
    isRunning = SUCCEEDED(result);
    if (isClosed) {
        if (created != nullptr) {
            created->Close();
        }
        return;
    }
    try {
        must(result);
        controller = created;
        must(controller->get_CoreWebView2(&view));
        configure(view.Get());
        content.connect(environment.Get(), view.Get());
        navigation.connect(view.Get());
        prompts.connect(view.Get());
        connect();
        auto const done = handle<ICoreWebView2AddScriptToExecuteOnDocumentCreatedCompletedHandler>(
            [this](HRESULT outcome, LPCWSTR) { onScript(outcome); });
        must(view->AddScriptToExecuteOnDocumentCreated(script.c_str(), done.Get()));
    } catch (const Broken& problem) {
        fail(problem.code());
    }
}

void Browser::onScript(HRESULT result) {
    if (isClosed) {
        return;
    }
    if (FAILED(result)) {
        fail(result);
        return;
    }
    isReady = true;
    line.tell(
        Writer(Event::Ready).words(narrowOf(environment.Get(), &ICoreWebView2Environment::get_BrowserVersionString)));
}

void Browser::configure(ICoreWebView2* page) const {
    ComPtr<ICoreWebView2Settings> settings;
    must(page->get_Settings(&settings));
    BOOL const isInspectable = toBool((flags & INSPECTABLE) != 0);
    must(settings->put_IsScriptEnabled(toBool((flags & SCRIPT) != 0)));
    must(settings->put_IsWebMessageEnabled(TRUE));
    must(settings->put_AreDefaultScriptDialogsEnabled(FALSE));
    must(settings->put_IsStatusBarEnabled(FALSE));
    must(settings->put_AreDevToolsEnabled(isInspectable));
    must(settings->put_AreDefaultContextMenusEnabled(isInspectable));
    must(settings->put_AreHostObjectsAllowed(FALSE));
    must(settings->put_IsZoomControlEnabled(FALSE));
    must(settings->put_IsBuiltInErrorPageEnabled(FALSE));
    auto const details = as<ICoreWebView2Settings8>(settings);
    must(details->put_AreBrowserAcceleratorKeysEnabled(FALSE));
    must(details->put_IsPasswordAutosaveEnabled(FALSE));
    must(details->put_IsGeneralAutofillEnabled(FALSE));
    must(details->put_IsPinchZoomEnabled(FALSE));
    must(details->put_IsSwipeNavigationEnabled(FALSE));
    must(details->put_IsReputationCheckingRequired(TRUE));
}

void Browser::connect() {
    ICoreWebView2Controller* const frame = controller.Get();
    must(as<ICoreWebView2Controller4>(controller)->put_AllowExternalDrop(FALSE));
    listen<ICoreWebView2MoveFocusRequestedEventHandler>(
        frame, &ICoreWebView2Controller::add_MoveFocusRequested,
        [this](ICoreWebView2Controller*, ICoreWebView2MoveFocusRequestedEventArgs* args) {
            COREWEBVIEW2_MOVE_FOCUS_REASON reason = COREWEBVIEW2_MOVE_FOCUS_REASON_NEXT;
            must(args->get_Reason(&reason));
            must(args->put_Handled(TRUE));
            line.tell(Writer(Event::Left).flag(reason == COREWEBVIEW2_MOVE_FOCUS_REASON_PREVIOUS));
        });
    listen<ICoreWebView2FocusChangedEventHandler>(frame, &ICoreWebView2Controller::add_GotFocus,
                                                  [this](ICoreWebView2Controller*, IUnknown*) { onWatch(S_OK); });
    listen<ICoreWebView2FocusChangedEventHandler>(frame, &ICoreWebView2Controller::add_LostFocus,
                                                  [this](ICoreWebView2Controller*, IUnknown*) { onWatch(S_FALSE); });
    listen<ICoreWebView2AcceleratorKeyPressedEventHandler>(
        frame, &ICoreWebView2Controller::add_AcceleratorKeyPressed,
        [this](ICoreWebView2Controller*, ICoreWebView2AcceleratorKeyPressedEventArgs* args) { onKey(args); });
}

void Browser::onWatch(HRESULT result) {
    line.tell(Writer(Event::Focused).flag(result == S_OK));
}

void Browser::onKey(ICoreWebView2AcceleratorKeyPressedEventArgs* args) {
    COREWEBVIEW2_KEY_EVENT_KIND kind = COREWEBVIEW2_KEY_EVENT_KIND_KEY_UP;
    must(args->get_KeyEventKind(&kind));
    if (kind != COREWEBVIEW2_KEY_EVENT_KIND_KEY_DOWN && kind != COREWEBVIEW2_KEY_EVENT_KIND_SYSTEM_KEY_DOWN) {
        return;
    }
    UINT code = 0;
    must(args->get_VirtualKey(&code));
    Key const key{code, held()};
    if (std::ranges::find(kept, key) == kept.end()) {
        return;
    }
    must(args->put_Handled(TRUE));
    COREWEBVIEW2_PHYSICAL_KEY_STATUS status{};
    must(args->get_PhysicalKeyStatus(&status));
    if (status.WasKeyDown == FALSE) {
        line.tell(Writer(Event::Pressed).number(key.first).number(key.second));
    }
}

void Browser::onChange() {
    if (!controller) {
        return;
    }
    controller->put_IsVisible(toBool(window->isShown()));
    controller->put_Bounds(window->page());
    controller->NotifyParentWindowPositionChanged();
}

void Browser::load(Reader& reader) {
    must(view->Navigate(toWide(reader.text()).c_str()));
}

void Browser::reload(Reader& /*reader*/) {
    must(view->Reload());
}

void Browser::stop(Reader& /*reader*/) {
    must(view->Stop());
}

void Browser::move(Reader& reader) {
    must(reader.flag() ? view->GoBack() : view->GoForward());
}

void Browser::zoom(Reader& reader) {
    double const factor = reader.decimal();
    if (std::isfinite(factor) && factor > 0 && factor <= LARGEST_ZOOM) {
        must(controller->put_ZoomFactor(factor));
    }
}

void Browser::print(Reader& /*reader*/) {
    must(as<ICoreWebView2_16>(view)->ShowPrintUI(COREWEBVIEW2_PRINT_DIALOG_KIND_SYSTEM));
}

void Browser::send(Reader& reader) {
    content.send(reader.text());
}

void Browser::evaluate(Reader& reader) {
    std::uint32_t const id = reader.number();
    content.evaluate(id, reader.text());
}

void Browser::find(Reader& reader) {
    std::uint32_t const id = reader.number();
    static_cast<void>(reader.flag());
    content.find(id, reader.text());
}

void Browser::focus(Reader& reader) {
    if (!reader.flag()) {
        window->release();
        return;
    }
    if (window->isShown()) {
        must(controller->MoveFocus(COREWEBVIEW2_MOVE_FOCUS_REASON_PROGRAMMATIC));
    }
}

void Browser::decided(Reader& reader) {
    std::uint32_t const id = reader.number();
    static_cast<void>(content.decided(id, reader.flag()));
}

void Browser::answered(Reader& reader) {
    std::uint32_t const id = reader.number();
    bool const isConfirmed = reader.flag();
    prompts.answered(id, isConfirmed, reader.text());
}

void Browser::served(Reader& reader) {
    content.served(reader);
}

void Browser::granted(Reader& reader) {
    std::uint32_t const id = reader.number();
    prompts.granted(id, reader.flag());
}

void Browser::attach(Reader& reader) {
    auto* const parent = std::bit_cast<HWND>(reader.wide());
    if (parent == nullptr) {
        window->detach();
        return;
    }
    static_cast<void>(window->attach(parent));
}

void Browser::place(Reader& reader) {
    Area const bounds = areaOf(reader);
    window->place(bounds, areaOf(reader));
}

void Browser::keep(Reader& reader) {
    std::uint32_t const count = reader.number();
    if (count > MOST_KEYS) {
        throw Broken(E_INVALIDARG);
    }
    kept.clear();
    for (std::uint32_t index = 0; index < count; index += 1) {
        std::uint32_t const code = reader.number();
        kept.emplace_back(code, reader.number());
    }
}

void Browser::close() {
    isClosed = true;
    if (folder) {
        folder->leave();
    }
    content.clear();
    navigation.clear();
    prompts.clear();
    if (controller) {
        controller->Close();
    }
    view.Reset();
    controller.Reset();
    window.reset();
}

bool Browser::isGone() const {
    bool const isShared = folder && folder->isShared();
    return awaiting == 0 && (isShared || !isRunning);
}

void Browser::clean() {
    environment.Reset();
    if (folder) {
        folder->remove();
    }
}

}

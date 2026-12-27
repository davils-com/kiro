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

#include "navigation.h"

#include <filesystem>
#include <iterator>
#include <utility>

namespace kiro::web {

namespace {

constexpr double STARTED = 0.1;
constexpr double SHOWN = 0.5;
constexpr double READ = 0.8;
constexpr int REFUSED = 400;

std::uint8_t maskOf(Flag flag, bool isSet) {
    return isSet ? static_cast<std::uint8_t>(flag) : std::uint8_t{0};
}

std::uint8_t flagsOf(ICoreWebView2NavigationStartingEventArgs* args) {
    ComPtr<ICoreWebView2NavigationStartingEventArgs3> details;
    must(args->QueryInterface(IID_PPV_ARGS(&details)));
    COREWEBVIEW2_NAVIGATION_KIND kind = COREWEBVIEW2_NAVIGATION_KIND_NEW_DOCUMENT;
    must(details->get_NavigationKind(&kind));
    bool const isPersonal = isSet(args, &ICoreWebView2NavigationStartingEventArgs::get_IsUserInitiated);
    bool const isRedirected = isSet(args, &ICoreWebView2NavigationStartingEventArgs::get_IsRedirected);
    bool const isReturning = kind != COREWEBVIEW2_NAVIGATION_KIND_NEW_DOCUMENT;
    std::uint32_t const flags = std::uint32_t{maskOf(Flag::Personal, isPersonal)} |
                                std::uint32_t{maskOf(Flag::Returning, isReturning)} |
                                std::uint32_t{maskOf(Flag::Redirected, isRedirected)};
    return static_cast<std::uint8_t>(flags);
}

bool isPageOfError(ICoreWebView2NavigationCompletedEventArgs* args) {
    ComPtr<ICoreWebView2NavigationCompletedEventArgs2> details;
    int status = 0;
    bool const isKnown =
        SUCCEEDED(args->QueryInterface(IID_PPV_ARGS(&details))) && SUCCEEDED(details->get_HttpStatusCode(&status));
    return isKnown && status >= REFUSED;
}

bool isUntrusted(COREWEBVIEW2_WEB_ERROR_STATUS status) {
    return status >= COREWEBVIEW2_WEB_ERROR_STATUS_CERTIFICATE_COMMON_NAME_IS_INCORRECT &&
           status <= COREWEBVIEW2_WEB_ERROR_STATUS_CERTIFICATE_IS_INVALID;
}

}

Navigation::Navigation(Line& line) : line(line) {}

void Navigation::connect(ICoreWebView2* page) {
    view = page;
    listen<ICoreWebView2NavigationStartingEventHandler>(
        page, &ICoreWebView2::add_NavigationStarting,
        [this](ICoreWebView2*, ICoreWebView2NavigationStartingEventArgs* args) { onStart(args, Stage::Page); });
    listen<ICoreWebView2NavigationStartingEventHandler>(
        page, &ICoreWebView2::add_FrameNavigationStarting,
        [this](ICoreWebView2*, ICoreWebView2NavigationStartingEventArgs* args) { onStart(args, Stage::Frame); });
    listen<ICoreWebView2NavigationCompletedEventHandler>(
        page, &ICoreWebView2::add_NavigationCompleted,
        [this](ICoreWebView2*, ICoreWebView2NavigationCompletedEventArgs* args) { onEnd(args); });
    listen<ICoreWebView2ContentLoadingEventHandler>(
        page, &ICoreWebView2::add_ContentLoading,
        [this](ICoreWebView2*, ICoreWebView2ContentLoadingEventArgs*) { onContent(); });
    listen<ICoreWebView2DOMContentLoadedEventHandler>(
        as<ICoreWebView2_2>(view).Get(), &ICoreWebView2_2::add_DOMContentLoaded,
        [this](ICoreWebView2*, ICoreWebView2DOMContentLoadedEventArgs*) { onRead(); });
    listen<ICoreWebView2SourceChangedEventHandler>(
        page, &ICoreWebView2::add_SourceChanged,
        [this](ICoreWebView2*, ICoreWebView2SourceChangedEventArgs* args) { onSource(args); });
    listen<ICoreWebView2DocumentTitleChangedEventHandler>(page, &ICoreWebView2::add_DocumentTitleChanged,
                                                          [this](ICoreWebView2*, IUnknown*) { tellTitle(); });
    listen<ICoreWebView2HistoryChangedEventHandler>(page, &ICoreWebView2::add_HistoryChanged,
                                                    [this](ICoreWebView2*, IUnknown*) { tellHistory(); });
    listen<ICoreWebView2NewWindowRequestedEventHandler>(
        page, &ICoreWebView2::add_NewWindowRequested,
        [this](ICoreWebView2*, ICoreWebView2NewWindowRequestedEventArgs* args) { onWindow(args); });
    listen<ICoreWebView2ProcessFailedEventHandler>(
        page, &ICoreWebView2::add_ProcessFailed,
        [this](ICoreWebView2*, ICoreWebView2ProcessFailedEventArgs* args) { onProcess(args); });
    connectGuards(page);
}

void Navigation::connectGuards(ICoreWebView2* page) {
    ComPtr<ICoreWebView2> const base = page;
    listen<ICoreWebView2DownloadStartingEventHandler>(
        as<ICoreWebView2_4>(base).Get(), &ICoreWebView2_4::add_DownloadStarting,
        [this](ICoreWebView2*, ICoreWebView2DownloadStartingEventArgs* args) { onDownload(args); });
    listen<ICoreWebView2ClientCertificateRequestedEventHandler>(
        as<ICoreWebView2_5>(base).Get(), &ICoreWebView2_5::add_ClientCertificateRequested,
        [](ICoreWebView2*, ICoreWebView2ClientCertificateRequestedEventArgs* args) {
            must(args->put_SelectedCertificate(nullptr));
            must(args->put_Handled(TRUE));
        });
    listen<ICoreWebView2BasicAuthenticationRequestedEventHandler>(
        as<ICoreWebView2_10>(base).Get(), &ICoreWebView2_10::add_BasicAuthenticationRequested,
        [](ICoreWebView2*, ICoreWebView2BasicAuthenticationRequestedEventArgs* args) { must(args->put_Cancel(TRUE)); });
    listen<ICoreWebView2ServerCertificateErrorDetectedEventHandler>(
        as<ICoreWebView2_14>(base).Get(), &ICoreWebView2_14::add_ServerCertificateErrorDetected,
        [](ICoreWebView2*, ICoreWebView2ServerCertificateErrorDetectedEventArgs* args) {
            must(args->put_Action(COREWEBVIEW2_SERVER_CERTIFICATE_ERROR_ACTION_CANCEL));
        });
    listen<ICoreWebView2LaunchingExternalUriSchemeEventHandler>(
        as<ICoreWebView2_18>(base).Get(), &ICoreWebView2_18::add_LaunchingExternalUriScheme,
        [](ICoreWebView2*, ICoreWebView2LaunchingExternalUriSchemeEventArgs* args) { must(args->put_Cancel(TRUE)); });
}

void Navigation::onStart(ICoreWebView2NavigationStartingEventArgs* args, Stage stage) {
    must(args->put_Cancel(TRUE));
    std::uint64_t id = 0;
    must(args->get_NavigationId(&id));
    bool const isPage = stage == Stage::Page;
    if (isPage) {
        refused.insert(id);
    }
    std::string const address = narrowOf(args, &ICoreWebView2NavigationStartingEventArgs::get_Uri);
    if (!line.isAllowed(stage, flagsOf(args), address)) {
        return;
    }
    must(args->put_Cancel(FALSE));
    if (isPage) {
        refused.erase(id);
        current = id;
        isOffered = false;
        isMoved = false;
        tellProgress(true, STARTED);
    }
}

void Navigation::onEnd(ICoreWebView2NavigationCompletedEventArgs* args) {
    std::uint64_t ended = 0;
    must(args->get_NavigationId(&ended));
    refused.erase(ended);
    if (refused.empty()) {
        letWindowsGo();
    }
    if (ended != current) {
        return;
    }
    tellTitle();
    tellProgress(false, 1);
    tellHistory();
    bool const isDone = isSet(args, &ICoreWebView2NavigationCompletedEventArgs::get_IsSuccess);
    if (isDone || isPageOfError(args)) {
        line.tell(Writer(Event::Loaded).words(narrowOf(view.Get(), &ICoreWebView2::get_Source)));
        return;
    }
    COREWEBVIEW2_WEB_ERROR_STATUS status = COREWEBVIEW2_WEB_ERROR_STATUS_UNKNOWN;
    must(args->get_WebErrorStatus(&status));
    bool const isHarmless = isOffered || status == COREWEBVIEW2_WEB_ERROR_STATUS_OPERATION_CANCELED;
    isOffered = false;
    if (isHarmless) {
        return;
    }
    if (isUntrusted(status)) {
        line.fail(Failure::NotTrusted, "");
        return;
    }
    line.fail(Failure::NotLoaded, "WebView2 error " + std::to_string(static_cast<int>(status)));
}

void Navigation::onWindow(ICoreWebView2NewWindowRequestedEventArgs* args) {
    must(args->put_Handled(TRUE));
    if (!refused.empty()) {
        must(args->GetDeferral(&windows.emplace_back()));
    }
    bool const isPersonal = isSet(args, &ICoreWebView2NewWindowRequestedEventArgs::get_IsUserInitiated);
    std::string const address = narrowOf(args, &ICoreWebView2NewWindowRequestedEventArgs::get_Uri);
    line.ask(line.next(), Stage::Window, maskOf(Flag::Personal, isPersonal), address);
}

void Navigation::onDownload(ICoreWebView2DownloadStartingEventArgs* args) {
    must(args->put_Cancel(TRUE));
    must(args->put_Handled(TRUE));
    isOffered = true;
    ComPtr<ICoreWebView2DownloadOperation> download;
    must(args->get_DownloadOperation(&download));
    std::string const address = narrowOf(download.Get(), &ICoreWebView2DownloadOperation::get_Uri);
    std::filesystem::path const file = wideOf(args, &ICoreWebView2DownloadStartingEventArgs::get_ResultFilePath);
    line.tell(Writer(Event::Offered).words(address).words(toNarrow(file.filename().wstring())).flag(false));
}

void Navigation::onProcess(ICoreWebView2ProcessFailedEventArgs* args) {
    COREWEBVIEW2_PROCESS_FAILED_KIND kind = COREWEBVIEW2_PROCESS_FAILED_KIND_UNKNOWN_PROCESS_EXITED;
    must(args->get_ProcessFailedKind(&kind));
    if (kind == COREWEBVIEW2_PROCESS_FAILED_KIND_BROWSER_PROCESS_EXITED) {
        line.end();
        return;
    }
    if (kind == COREWEBVIEW2_PROCESS_FAILED_KIND_RENDER_PROCESS_EXITED) {
        line.fail(Failure::Crashed, "");
    }
}

void Navigation::onSource(ICoreWebView2SourceChangedEventArgs* args) {
    bool const isNew = isSet(args, &ICoreWebView2SourceChangedEventArgs::get_IsNewDocument);
    isMoved = isMoved || isNew;
    tellPlace(isNew ? Event::Moved : Event::Renamed);
}

void Navigation::onContent() {
    if (!isMoved) {
        isMoved = true;
        tellPlace(Event::Moved);
    }
    tellProgress(true, SHOWN);
}

void Navigation::onRead() {
    tellTitle();
    tellProgress(true, READ);
}

void Navigation::letWindowsGo() {
    for (auto const& window : std::exchange(windows, {})) {
        static_cast<void>(window->Complete());
    }
}

void Navigation::tellPlace(Event event) {
    line.tell(Writer(event).words(narrowOf(view.Get(), &ICoreWebView2::get_Source)));
    tellHistory();
}

void Navigation::tellTitle() {
    line.tell(Writer(Event::Titled).words(narrowOf(view.Get(), &ICoreWebView2::get_DocumentTitle)));
}

void Navigation::tellHistory() {
    bool const hasPrevious = isSet(view.Get(), &ICoreWebView2::get_CanGoBack);
    bool const hasNext = isSet(view.Get(), &ICoreWebView2::get_CanGoForward);
    line.tell(Writer(Event::Remembered).flag(hasPrevious).flag(hasNext));
}

void Navigation::tellProgress(bool isLoading, double progress) {
    line.tell(Writer(Event::Progressed).flag(isLoading).decimal(progress));
}

void Navigation::clear() {
    letWindowsGo();
    view.Reset();
}

}

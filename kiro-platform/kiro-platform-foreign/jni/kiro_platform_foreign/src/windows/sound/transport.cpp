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

#include "transport.h"

#include "base/runtime.h"

#include <shcore.h>
#include <shlwapi.h>
#include <systemmediatransportcontrolsinterop.h>
#include <windows.storage.streams.h>

namespace kiro::sound {

using namespace ABI::Windows::Media;
using namespace ABI::Windows::Storage::Streams;
using ABI::Windows::Foundation::TimeSpan;

namespace {

ComPtr<ISystemMediaTransportControls> controlsOf(HWND window) {
    prepare();
    ComPtr<ISystemMediaTransportControls> controls;
    auto const factory =
        factoryOf<ISystemMediaTransportControlsInterop>(RuntimeClass_Windows_Media_SystemMediaTransportControls);
    must(factory->GetForWindow(window, IID_PPV_ARGS(&controls)));
    return controls;
}

ComPtr<IRandomAccessStreamReference> pictureOf(const std::vector<BYTE>& cover) {
    ComPtr<IStream> bytes;
    bytes.Attach(SHCreateMemStream(cover.data(), static_cast<UINT>(cover.size())));
    if (!bytes) {
        throw Broken(E_OUTOFMEMORY);
    }
    ComPtr<IRandomAccessStream> stream;
    must(CreateRandomAccessStreamOverStream(bytes.Get(), BSOS_DEFAULT, IID_PPV_ARGS(&stream)));
    ComPtr<IRandomAccessStreamReference> picture;
    auto const factory = factoryOf<IRandomAccessStreamReferenceStatics>(
        RuntimeClass_Windows_Storage_Streams_RandomAccessStreamReference);
    must(factory->CreateFromStream(stream.Get(), &picture));
    return picture;
}

}

Transport::Transport(HWND window, std::wstring app, const Keys& keys)
    : app(std::move(app)), controls(controlsOf(window)), timeline(as<ISystemMediaTransportControls2>(controls)),
      pressed(
          controls, &ISystemMediaTransportControls::add_ButtonPressed,
          &ISystemMediaTransportControls::remove_ButtonPressed,
          [onPressed = keys.onPressed](auto* /*sender*/, ISystemMediaTransportControlsButtonPressedEventArgs* event) {
              auto button = SystemMediaTransportControlsButton_Play;
              must(event->get_Button(&button));
              onPressed(static_cast<std::int32_t>(button));
          }),
      placed(timeline, &ISystemMediaTransportControls2::add_PlaybackPositionChangeRequested,
             &ISystemMediaTransportControls2::remove_PlaybackPositionChangeRequested,
             [onPlaced = keys.onPlaced](auto* /*sender*/, IPlaybackPositionChangeRequestedEventArgs* event) {
                 TimeSpan position{};
                 must(event->get_RequestedPlaybackPosition(&position));
                 onPlaced(position.Duration);
             }) {}

Transport::~Transport() {
    try {
        clear();
    } catch (const Broken&) {
        controls->put_IsEnabled(FALSE);
    }
}

void Transport::enable(const Status& status) const {
    must(controls->put_IsEnabled(TRUE));
    must(controls->put_IsPlayEnabled(TRUE));
    must(controls->put_IsPauseEnabled(TRUE));
    must(controls->put_IsStopEnabled(TRUE));
    must(controls->put_IsNextEnabled(status.hasNext ? TRUE : FALSE));
    must(controls->put_IsPreviousEnabled(status.hasPrevious ? TRUE : FALSE));
    must(controls->put_PlaybackStatus(status.isPlaying ? MediaPlaybackStatus_Playing : MediaPlaybackStatus_Paused));
    must(timeline->put_PlaybackRate(status.speed));
}

void Transport::describe(const Song& song) const {
    auto const updater = emptied();
    must(updater->put_Type(MediaPlaybackType_Music));
    must(updater->put_AppMediaId(textOf(app).get()));
    ComPtr<IMusicDisplayProperties> music;
    must(updater->get_MusicProperties(&music));
    must(music->put_Title(textOf(song.title).get()));
    must(music->put_Artist(textOf(song.artist).get()));
    must(as<IMusicDisplayProperties2>(music)->put_AlbumTitle(textOf(song.album).get()));
    if (!song.cover.empty()) {
        must(updater->put_Thumbnail(pictureOf(song.cover).Get()));
    }
    must(updater->Update());
}

void Transport::place(std::int64_t length, std::int64_t position) const {
    auto const place = instanceOf<ISystemMediaTransportControlsTimelineProperties>(
        RuntimeClass_Windows_Media_SystemMediaTransportControlsTimelineProperties);
    must(place->put_StartTime({0}));
    must(place->put_MinSeekTime({0}));
    must(place->put_EndTime({length}));
    must(place->put_MaxSeekTime({length}));
    must(place->put_Position({position}));
    must(timeline->UpdateTimelineProperties(place.Get()));
}

void Transport::clear() const {
    must(controls->put_PlaybackStatus(MediaPlaybackStatus_Closed));
    must(emptied()->Update());
    place(0, 0);
    must(controls->put_IsEnabled(FALSE));
}

ComPtr<ISystemMediaTransportControlsDisplayUpdater> Transport::emptied() const {
    ComPtr<ISystemMediaTransportControlsDisplayUpdater> updater;
    must(controls->get_DisplayUpdater(&updater));
    must(updater->ClearAll());
    return updater;
}

}

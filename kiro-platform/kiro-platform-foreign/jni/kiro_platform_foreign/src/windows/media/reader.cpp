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

#include "reader.h"

#include "base/variant.h"

#include <algorithm>
#include <array>
#include <mferror.h>
#include <propvarutil.h>
#include <ranges>
#include <string_view>
#include <utility>

namespace kiro::media {

namespace {

constexpr std::int64_t UNKNOWN = -1;
constexpr UINT32 PIXEL = 4;
constexpr DWORD MOST_STREAMS = 256;
constexpr ULONG BOX = 8;
constexpr std::size_t BOX_NAME = 4;
constexpr std::array<std::string_view, 7> BOXES{"ftyp", "moov", "mdat", "wide", "free", "skip", "pnot"};
constexpr auto SOURCE = static_cast<DWORD>(MF_SOURCE_READER_MEDIASOURCE);
constexpr DWORD LAST = DWORD{MF_SOURCE_READERF_ENDOFSTREAM} | DWORD{MF_SOURCE_READERF_ERROR};
constexpr DWORD CHANGES =
    DWORD{MF_SOURCE_READERF_NATIVEMEDIATYPECHANGED} | DWORD{MF_SOURCE_READERF_CURRENTMEDIATYPECHANGED};

bool isPresent(LPCWSTR library) {
    return LoadLibraryExW(library, nullptr, LOAD_LIBRARY_SEARCH_SYSTEM32) != nullptr;
}

bool isMpeg4(IStream* source) {
    constexpr LARGE_INTEGER START{};
    std::array<char, BOX> head{};
    ULONG count = 0;
    must(source->Seek(START, STREAM_SEEK_SET, nullptr));
    HRESULT const result = source->Read(head.data(), BOX, &count);
    must(source->Seek(START, STREAM_SEEK_SET, nullptr));
    if (FAILED(result) || count != BOX) {
        return false;
    }
    auto const name = std::string_view(head.data(), head.size()).substr(BOX_NAME);
    return std::ranges::find(BOXES, name) != BOXES.end();
}

ComPtr<IMFByteStream> bytesOf(IStream* source, const std::optional<std::wstring>& type) {
    ComPtr<IMFByteStream> bytes;
    must(MFCreateMFByteStreamOnStream(source, &bytes));
    if (type) {
        must(as<IMFAttributes>(bytes)->SetString(MF_BYTESTREAM_CONTENT_TYPE, type->c_str()));
    }
    return bytes;
}

ComPtr<IMFAttributes> optionsOf(Kind kind) {
    ComPtr<IMFAttributes> options;
    must(MFCreateAttributes(&options, 2));
    if (kind == Kind::FILM) {
        must(options->SetUINT32(MF_SOURCE_READER_ENABLE_ADVANCED_VIDEO_PROCESSING, TRUE));
        must(options->SetUINT32(MF_XVP_DISABLE_FRC, TRUE));
    }
    return options;
}

ComPtr<IMFMediaType> typeOf(REFGUID major, REFGUID minor) {
    ComPtr<IMFMediaType> type;
    must(MFCreateMediaType(&type));
    must(type->SetGUID(MF_MT_MAJOR_TYPE, major));
    must(type->SetGUID(MF_MT_SUBTYPE, minor));
    return type;
}

std::optional<SIZE> seenIn(IMFMediaType* type, REFGUID aperture) {
    MFVideoArea area{};
    bool const isKnown = SUCCEEDED(type->GetBlob(aperture, reinterpret_cast<UINT8*>(&area), sizeof(area), nullptr));
    return isKnown && area.Area.cx > 0 && area.Area.cy > 0 ? std::optional(area.Area) : std::nullopt;
}

Sound soundOf(IMFMediaType* type) {
    Sound sound;
    must(type->GetUINT32(MF_MT_AUDIO_SAMPLES_PER_SECOND, &sound.rate));
    must(type->GetUINT32(MF_MT_AUDIO_NUM_CHANNELS, &sound.channels));
    return sound;
}

Pictures picturesOf(IMFMediaType* type) {
    Pictures pictures;
    must(MFGetAttributeSize(type, MF_MT_FRAME_SIZE, &pictures.width, &pictures.height));
    pictures.stride = static_cast<INT32>(MFGetAttributeUINT32(type, MF_MT_DEFAULT_STRIDE, pictures.width * PIXEL));
    return pictures;
}

}

bool isReady() {
    static bool const isStarted = [] {
        prepare();
        bool const isInstalled = isPresent(L"mfplat.dll") && isPresent(L"mfreadwrite.dll");
        return isInstalled && SUCCEEDED(MFStartup(MF_VERSION, MFSTARTUP_LITE));
    }();
    return isStarted;
}

Reader::Reader(IStream* source, const std::optional<std::wstring>& type, Kind kind) : kind(kind) {
    must(isReady() ? S_OK : MF_E_PLATFORM_NOT_INITIALIZED);
    bool const isBackward = isMpeg4(source);
    must(MFCreateSourceReaderFromByteStream(bytesOf(source, type).Get(), optionsOf(kind).Get(), &reader));
    must(reader->SetStreamSelection(static_cast<DWORD>(MF_SOURCE_READER_ALL_STREAMS), FALSE));
    select(isBackward);
}

std::vector<DWORD> Reader::streamsOf(bool isBackward) const {
    GUID const wanted = kind == Kind::FILM ? MFMediaType_Video : MFMediaType_Audio;
    std::vector<DWORD> found;
    for (DWORD index = 0; index < MOST_STREAMS; ++index) {
        ComPtr<IMFMediaType> type;
        HRESULT const result = reader->GetNativeMediaType(index, 0, &type);
        if (result == MF_E_INVALIDSTREAMNUMBER) {
            break;
        }
        GUID major{};
        if (SUCCEEDED(result) && SUCCEEDED(type->GetMajorType(&major)) && major == wanted) {
            found.push_back(index);
        }
    }
    if (isBackward) {
        std::ranges::reverse(found);
    }
    return found;
}

bool Reader::isPlayable(DWORD candidate) const {
    auto const wanted = kind == Kind::FILM ? typeOf(MFMediaType_Video, MFVideoFormat_RGB32)
                                           : typeOf(MFMediaType_Audio, MFAudioFormat_Float);
    must(reader->SetStreamSelection(candidate, TRUE));
    bool const isSet = SUCCEEDED(reader->SetCurrentMediaType(candidate, nullptr, wanted.Get()));
    if (!isSet) {
        must(reader->SetStreamSelection(candidate, FALSE));
    }
    return isSet;
}

void Reader::select(bool isBackward) {
    auto const streams = streamsOf(isBackward);
    auto const playable = std::ranges::find_if(streams, [this](DWORD candidate) { return isPlayable(candidate); });
    must(playable == streams.end() ? MF_E_TOPO_CODEC_NOT_FOUND : S_OK);
    stream = *playable;
}

std::int64_t Reader::length() const {
    Variant value;
    LONGLONG ticks = UNKNOWN;
    bool const isKnown = SUCCEEDED(reader->GetPresentationAttribute(SOURCE, MF_PD_DURATION, &value.get()));
    return isKnown && SUCCEEDED(PropVariantToInt64(value.get(), &ticks)) ? ticks : UNKNOWN;
}

Shape Reader::shape() const {
    ComPtr<IMFMediaType> type;
    must(reader->GetNativeMediaType(stream, 0, &type));
    GUID codec{};
    must(type->GetGUID(MF_MT_SUBTYPE, &codec));
    Shape shape{.codec = codec.Data1, .degrees = MFGetAttributeUINT32(type.Get(), MF_MT_VIDEO_ROTATION, 0)};
    must(MFGetAttributeSize(type.Get(), MF_MT_FRAME_SIZE, &shape.width, &shape.height));
    auto const seen = seenIn(type.Get(), MF_MT_MINIMUM_DISPLAY_APERTURE);
    if (auto const area = seen ? seen : seenIn(type.Get(), MF_MT_GEOMETRIC_APERTURE)) {
        shape.width = std::min(shape.width, static_cast<UINT32>(area->cx));
        shape.height = std::min(shape.height, static_cast<UINT32>(area->cy));
    }
    MFGetAttributeRatio(type.Get(), MF_MT_PIXEL_ASPECT_RATIO, &shape.across, &shape.down);
    MFGetAttributeRatio(type.Get(), MF_MT_FRAME_RATE, &shape.frames, &shape.seconds);
    return shape;
}

Sound Reader::listen() {
    std::scoped_lock const guard(lock);
    agree(typeOf(MFMediaType_Audio, MFAudioFormat_Float));
    kept = first();
    requireWhole();
    sound = soundOf(chosen().Get());
    if (sound.channels != ownChannels() && SUCCEEDED(go(0))) {
        kept.reset();
    }
    return sound;
}

UINT32 Reader::ownChannels() const {
    ComPtr<IMFMediaType> type;
    must(reader->GetNativeMediaType(stream, 0, &type));
    return MFGetAttributeUINT32(type.Get(), MF_MT_AUDIO_NUM_CHANNELS, sound.channels);
}

HRESULT Reader::go(std::int64_t ticks) {
    Variant position;
    must(InitPropVariantFromInt64(ticks, &position.get()));
    return reader->SetCurrentPosition(GUID_NULL, position.get());
}

Pictures Reader::watch(UINT32 width, UINT32 height, UINT32 degrees) {
    std::scoped_lock const guard(lock);
    ComPtr<IMFMediaType> const wanted = typeOf(MFMediaType_Video, MFVideoFormat_RGB32);
    must(MFSetAttributeSize(wanted.Get(), MF_MT_FRAME_SIZE, width, height));
    must(MFSetAttributeRatio(wanted.Get(), MF_MT_PIXEL_ASPECT_RATIO, 1, 1));
    must(wanted->SetUINT32(MF_MT_DEFAULT_STRIDE, width * PIXEL));
    must(wanted->SetUINT32(MF_MT_VIDEO_ROTATION, degrees));
    agree(wanted);
    pictures = picturesOf(chosen().Get());
    return pictures;
}

void Reader::seek(std::int64_t ticks) {
    std::scoped_lock const guard(lock);
    requireWhole();
    must(go(ticks));
    kept.reset();
}

Step Reader::take() {
    std::scoped_lock const guard(lock);
    Step step = kept ? std::move(*kept) : read();
    kept.reset();
    step.isChanged = isOther(step.flags);
    return step;
}

void Reader::agree(ComPtr<IMFMediaType> type) {
    requireWhole();
    must(reader->SetCurrentMediaType(stream, nullptr, type.Get()));
    keepRate();
    wish = std::move(type);
}

void Reader::keepRate() const {
    ComPtr<IMFSourceReaderEx> transforms;
    bool isLeft = kind == Kind::FILM && SUCCEEDED(reader.As(&transforms));
    for (DWORD index = 0; isLeft; ++index) {
        GUID category{};
        ComPtr<IMFTransform> transform;
        ComPtr<IMFAttributes> options;
        isLeft = SUCCEEDED(transforms->GetTransformForStream(stream, index, &category, &transform));
        bool const isProcessor = isLeft && category == MFT_CATEGORY_VIDEO_PROCESSOR;
        if (isProcessor && SUCCEEDED(transform->GetAttributes(&options))) {
            static_cast<void>(options->SetUINT32(MF_XVP_DISABLE_FRC, TRUE));
        }
    }
}

Step Reader::first() {
    Step step = read();
    while (!step.sample && (step.flags & LAST) == 0) {
        step = read();
    }
    step.flags &= ~CHANGES;
    return step;
}

Step Reader::read() {
    requireWhole();
    Step step;
    ComPtr<IMFSample> sample;
    HRESULT const result = reader->ReadSample(stream, 0, nullptr, &step.flags, &step.time, &sample);
    isBroken = FAILED(result) || (step.flags & MF_SOURCE_READERF_ERROR) != 0;
    must(result);
    if (!isBroken && (step.flags & MF_SOURCE_READERF_NATIVEMEDIATYPECHANGED) != 0) {
        must(reader->SetCurrentMediaType(stream, nullptr, wish.Get()));
        keepRate();
    }
    if (sample) {
        step.sample = std::make_shared<Sample>(std::move(sample));
    }
    return step;
}

bool Reader::isOther(DWORD flags) const {
    if ((flags & CHANGES) == 0 || isBroken) {
        return false;
    }
    auto const type = chosen();
    return kind == Kind::FILM ? picturesOf(type.Get()) != pictures : soundOf(type.Get()) != sound;
}

void Reader::requireWhole() const {
    must(isBroken ? MF_E_INVALIDREQUEST : S_OK);
}

ComPtr<IMFMediaType> Reader::chosen() const {
    ComPtr<IMFMediaType> type;
    must(reader->GetCurrentMediaType(stream, &type));
    return type;
}

}

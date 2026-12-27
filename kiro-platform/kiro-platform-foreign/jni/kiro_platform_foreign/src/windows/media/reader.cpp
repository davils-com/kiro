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

#include <mferror.h>
#include <propvarutil.h>

namespace kiro::media {

namespace {

constexpr std::int64_t UNKNOWN = -1;
constexpr UINT32 PIXEL = 4;
constexpr auto SOURCE = static_cast<DWORD>(MF_SOURCE_READER_MEDIASOURCE);
constexpr DWORD LAST = DWORD{MF_SOURCE_READERF_ENDOFSTREAM} | DWORD{MF_SOURCE_READERF_ERROR};
constexpr DWORD CHANGES =
    DWORD{MF_SOURCE_READERF_NATIVEMEDIATYPECHANGED} | DWORD{MF_SOURCE_READERF_CURRENTMEDIATYPECHANGED};

bool isPresent(LPCWSTR library) {
    return LoadLibraryExW(library, nullptr, LOAD_LIBRARY_SEARCH_SYSTEM32) != nullptr;
}

DWORD streamOf(Kind kind) {
    return static_cast<DWORD>(kind == Kind::FILM ? MF_SOURCE_READER_FIRST_VIDEO_STREAM
                                                 : MF_SOURCE_READER_FIRST_AUDIO_STREAM);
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
    must(MFCreateAttributes(&options, 1));
    if (kind == Kind::FILM) {
        must(options->SetUINT32(MF_SOURCE_READER_ENABLE_ADVANCED_VIDEO_PROCESSING, TRUE));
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

Reader::Reader(IStream* source, const std::optional<std::wstring>& type, Kind kind)
    : kind(kind), stream(streamOf(kind)) {
    must(isReady() ? S_OK : MF_E_PLATFORM_NOT_INITIALIZED);
    must(MFCreateSourceReaderFromByteStream(bytesOf(source, type).Get(), optionsOf(kind).Get(), &reader));
    must(reader->SetStreamSelection(static_cast<DWORD>(MF_SOURCE_READER_ALL_STREAMS), FALSE));
    must(reader->SetStreamSelection(stream, TRUE));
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
    return sound;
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
    Variant position;
    must(InitPropVariantFromInt64(ticks, &position.get()));
    must(reader->SetCurrentPosition(GUID_NULL, position.get()));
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
    wish = std::move(type);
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

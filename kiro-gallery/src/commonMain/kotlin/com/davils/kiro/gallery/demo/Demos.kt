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

package com.davils.kiro.gallery.demo

import com.davils.kiro.gallery.page.DemoSection
import com.davils.kiro.gallery.page.GalleryCategory
import com.davils.kiro.gallery.page.GalleryDemo

internal val demos: List<GalleryDemo> = listOf(
    GalleryDemo(
        name = "Accessibility",
        category = GalleryCategory.Utilities,
        sections = listOf(
            DemoSection(name = "Accessibility", title = "Preferences") { AccessibilityDemo() },
            DemoSection(name = "Focus") { FocusDemo() },
        ),
    ),
    GalleryDemo(
        name = "Accordion",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Accordion") { AccordionDemo() },
            DemoSection(
                name = "Accordion Multiple",
                title = "Accordion · Several open items",
            ) { AccordionMultipleDemo() },
            DemoSection(name = "Accordion Disabled", title = "Accordion · Disabled item") { AccordionDisabledDemo() },
            DemoSection(name = "Accordion Icons", title = "Accordion · With icons") { AccordionIconsDemo() },
            DemoSection(name = "Collapsible") { CollapsibleDemo() },
            DemoSection(
                name = "Collapsible List",
                title = "Collapsible · With visible items",
            ) { CollapsibleListDemo() },
            DemoSection(
                name = "Collapsible Details",
                title = "Collapsible · Show details",
            ) { CollapsibleDetailsDemo() },
            DemoSection(name = "Collapsible Tree", title = "Collapsible · File tree") { CollapsibleTreeDemo() },
        ),
    ),
    GalleryDemo(
        name = "Action Bar",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Action Bar") { ActionBarDemo() },
            DemoSection(name = "Action Bar Top", title = "Top") { ActionBarTopDemo() },
            DemoSection(name = "Action Bar Custom", title = "Own parts") { ActionBarCustomDemo() },
        ),
    ),
    GalleryDemo(
        name = "Alert",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Alert") { AlertDemo() },
            DemoSection(name = "Alert Action", title = "With action") { AlertActionDemo() },
            DemoSection(name = "Alert Wide Action", title = "With a wide action") { AlertWideActionDemo() },
            DemoSection(name = "Alert Minimal", title = "Title or description only") { AlertMinimalDemo() },
        ),
    ),
    GalleryDemo(
        name = "Announcement",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Announcement") { AnnouncementDemo() },
            DemoSection(name = "Announcement Link", title = "As a link") { AnnouncementLinkDemo() },
            DemoSection(name = "Announcement Variants", title = "Variants and icon") { AnnouncementVariantsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Aspect Ratio",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Aspect Ratio") { AspectRatioDemo() },
            DemoSection(name = "Aspect Ratio Ratios", title = "Common ratios") { AspectRatioRatiosDemo() },
            DemoSection(name = "Aspect Ratio Media", title = "Media with caption") { AspectRatioMediaDemo() },
        ),
    ),
    GalleryDemo(
        name = "Audio Player",
        category = GalleryCategory.Audio,
        sections = listOf(
            DemoSection(name = "Audio Player Bar", title = "Bar") { AudioPlayerBarDemo() },
            DemoSection(name = "Audio Player Card", title = "Card") { AudioPlayerCardDemo() },
            DemoSection(name = "Audio Player Full", title = "Full view") { AudioPlayerFullDemo() },
            DemoSection(name = "Audio Player Mini", title = "Mini player") { AudioPlayerMiniDemo() },
            DemoSection(name = "Audio Playback", title = "With real sound") { AudioPlaybackDemo() },
            DemoSection(name = "Audio Converter", title = "Conversion to WAV") { AudioConverterDemo() },
        ),
    ),
    GalleryDemo(
        name = "Audio Timeline",
        category = GalleryCategory.Audio,
        sections = listOf(
            DemoSection(name = "Waveform") { WaveformDemo() },
            DemoSection(name = "Audio Clip") { AudioClipDemo() },
            DemoSection(name = "Clip Timeline") { ClipTimelineDemo() },
        ),
    ),
    GalleryDemo(
        name = "Audio Visualizer",
        category = GalleryCategory.Audio,
        sections = listOf(
            DemoSection(name = "Level Meter") { LevelMeterDemo() },
            DemoSection(name = "Goniometer") { GoniometerDemo() },
            DemoSection(name = "Oscilloscope") { OscilloscopeDemo() },
            DemoSection(name = "Spectrum Analyzer") { SpectrumAnalyzerDemo() },
            DemoSection(name = "Spectrogram") { SpectrogramDemo() },
            DemoSection(name = "Spectrum Bars") { SpectrumBarsDemo() },
            DemoSection(name = "Radial Spectrum") { RadialSpectrumDemo() },
            DemoSection(name = "Spectrum Wave") { SpectrumWaveDemo() },
        ),
    ),
    GalleryDemo(
        name = "Avatar",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Avatar") { AvatarDemo() },
            DemoSection(name = "Avatar Fallback", title = "Fallbacks") { AvatarFallbackDemo() },
            DemoSection(name = "Avatar Badge", title = "With badge") { AvatarBadgeDemo() },
            DemoSection(name = "Avatar Group", title = "Group with count") { AvatarGroupDemo() },
        ),
    ),
    GalleryDemo(
        name = "Badge",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Badge") { BadgeDemo() },
            DemoSection(name = "Badge Icons", title = "With icons") { BadgeIconsDemo() },
            DemoSection(name = "Badge Count", title = "Counts") { BadgeCountDemo() },
            DemoSection(name = "Badge Clickable", title = "Clickable") { BadgeClickableDemo() },
        ),
    ),
    GalleryDemo(name = "Brand Mark", category = GalleryCategory.Utilities) { BrandMarkDemo() },
    GalleryDemo(
        name = "Breadcrumb",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Breadcrumb") { BreadcrumbDemo() },
            DemoSection(name = "Breadcrumb Links", title = "Breadcrumb · Links") { BreadcrumbLinksDemo() },
            DemoSection(
                name = "Breadcrumb Separator",
                title = "Breadcrumb · Custom separator",
            ) { BreadcrumbSeparatorDemo() },
            DemoSection(
                name = "Breadcrumb Dropdown",
                title = "Breadcrumb · With a dropdown",
            ) { BreadcrumbDropdownDemo() },
            DemoSection(name = "History Breadcrumb") { HistoryBreadcrumbDemo() },
            DemoSection(name = "History Buttons") { HistoryButtonsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Button",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Button") { ButtonDemo() },
            DemoSection(name = "Button Sizes", title = "Button · Sizes") { ButtonSizesDemo() },
            DemoSection(name = "Button Icons", title = "Button · With icons") { ButtonIconsDemo() },
            DemoSection(name = "Button Loading", title = "Button · Loading") { ButtonLoadingDemo() },
            DemoSection(name = "Button Actions", title = "Button · Form actions") { ButtonActionsDemo() },
            DemoSection(name = "Button Group") { ButtonGroupDemo() },
            DemoSection(name = "Button Group Sizes", title = "Button Group · Sizes") { ButtonGroupSizesDemo() },
            DemoSection(
                name = "Button Group Vertical",
                title = "Button Group · Vertical",
            ) { ButtonGroupVerticalDemo() },
            DemoSection(name = "Button Group Split", title = "Button Group · Split button") { ButtonGroupSplitDemo() },
            DemoSection(name = "Button Group Text", title = "Button Group · With text") { ButtonGroupTextDemo() },
        ),
    ),
    GalleryDemo(
        name = "Calendar",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Calendar") { CalendarDemo() },
            DemoSection(name = "Calendar Range", title = "Calendar · Range") { CalendarRangeDemo() },
            DemoSection(name = "Calendar Multiple", title = "Calendar · Multiple days") { CalendarMultipleDemo() },
            DemoSection(name = "Calendar Disabled", title = "Calendar · Disabled days") { CalendarDisabledDemo() },
            DemoSection(name = "Calendar Week", title = "Calendar · Week numbers") { CalendarWeekDemo() },
            DemoSection(name = "Calendar State", title = "Calendar · Jump to today") { CalendarStateDemo() },
            DemoSection(name = "Date Picker") { DatePickerDemo() },
            DemoSection(name = "Date Picker Label", title = "Date Picker · With label") { DatePickerLabelDemo() },
            DemoSection(
                name = "Date Picker Disabled",
                title = "Date Picker · Disabled days",
            ) { DatePickerDisabledDemo() },
            DemoSection(name = "Date Picker Presets", title = "Date Picker · With presets") { DatePickerPresetsDemo() },
            DemoSection(name = "Date Picker Range", title = "Date Picker · Start and end") { DatePickerRangeDemo() },
            DemoSection(name = "Mini Calendar") { MiniCalendarDemo() },
            DemoSection(
                name = "Mini Calendar Week",
                title = "Date Picker Range · Mini Calendar · One week",
            ) { MiniCalendarWeekDemo() },
            DemoSection(
                name = "Mini Calendar Limits",
                title = "Date Picker Range · Mini Calendar · First and last day",
            ) { MiniCalendarLimitsDemo() },
            DemoSection(name = "Date Input") { DateInputDemo() },
            DemoSection(name = "Date Input With Time", title = "Date Input · With time") { DateInputWithTimeDemo() },
            DemoSection(name = "Date Input Limits", title = "Date Input · Limits") { DateInputLimitsDemo() },
            DemoSection(name = "Date Input States", title = "Date Input · States") { DateInputStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Card",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Card") { CardDemo() },
            DemoSection(name = "Card Form", title = "With a form") { CardFormDemo() },
            DemoSection(name = "Card Action", title = "Header action") { CardActionDemo() },
            DemoSection(name = "Card Size", title = "Sizes") { CardSizeDemo() },
        ),
    ),
    GalleryDemo(
        name = "Carousel",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Carousel") { CarouselDemo() },
            DemoSection(name = "Carousel Multiple", title = "Several items per view") { CarouselMultipleDemo() },
            DemoSection(name = "Carousel Vertical", title = "Vertical") { CarouselVerticalDemo() },
            DemoSection(name = "Carousel Controlled", title = "With a counter") { CarouselControlledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Chart",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Chart") { ChartDemo() },
            DemoSection(name = "Chart Line", title = "Line") { ChartLineDemo() },
            DemoSection(name = "Chart Area", title = "Stacked area") { ChartAreaDemo() },
            DemoSection(name = "Chart Pie", title = "Donut") { ChartPieDemo() },
            DemoSection(name = "Chart Radar", title = "Radar") { ChartRadarDemo() },
            DemoSection(name = "Chart Radial", title = "Radial bars") { ChartRadialDemo() },
        ),
    ),
    GalleryDemo(
        name = "Chat",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Chat", title = "A conversation") { ChatDemo() },
            DemoSection(name = "Chat Empty", title = "Before the first message") { ChatEmptyDemo() },
        ),
    ),
    GalleryDemo(
        name = "Checkbox",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Checkbox") { CheckboxDemo() },
            DemoSection(name = "Checkbox States", title = "States") { CheckboxStatesDemo() },
            DemoSection(name = "Checkbox Indeterminate", title = "Select all") { CheckboxIndeterminateDemo() },
            DemoSection(name = "Checkbox Description", title = "With description") { CheckboxDescriptionDemo() },
            DemoSection(name = "Checkbox Validation", title = "Validation") { CheckboxValidationDemo() },
        ),
    ),
    GalleryDemo(
        name = "Code Block",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Code Block") { CodeBlockDemo() },
            DemoSection(name = "Code Block Command", title = "Command with copy button") { CodeBlockCommandDemo() },
            DemoSection(name = "Code Block Diff", title = "Diff") { CodeBlockDiffDemo() },
            DemoSection(name = "Code Block Highlight", title = "Syntax highlighting") { CodeBlockHighlightDemo() },
            DemoSection(name = "Code Language", title = "A language of your own") { CodeLanguageDemo() },
            DemoSection(name = "Code Block Footer", title = "Error output with footer") { CodeBlockFooterDemo() },
        ),
    ),
    GalleryDemo(
        name = "Code Editor",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Code Editor") { CodeEditorDemo() },
            DemoSection(name = "Code Editor Read Only", title = "Read-only") { CodeEditorReadOnlyDemo() },
            DemoSection(name = "Code Editor Empty", title = "Empty") { CodeEditorEmptyDemo() },
        ),
    ),
    GalleryDemo(
        name = "Color Picker",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Color Picker") { ColorPickerDemo() },
            DemoSection(name = "Color Picker Swatches", title = "Opacity and swatches") { ColorPickerSwatchesDemo() },
            DemoSection(name = "Color Picker Popover", title = "In a popover") { ColorPickerPopoverDemo() },
            DemoSection(name = "Color Picker Disabled", title = "Disabled") { ColorPickerDisabledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Command",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Command") { CommandDemo() },
            DemoSection(name = "Command Groups", title = "Groups") { CommandGroupsDemo() },
            DemoSection(name = "Command Dialog", title = "In a dialog") { CommandDialogDemo() },
            DemoSection(name = "Command Pages", title = "Pages") { CommandPagesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Device Frame",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Safari") { SafariDemo() },
            DemoSection(name = "Safari Tabs", title = "Safari with tabs") { SafariTabsDemo() },
            DemoSection(name = "IPhone", title = "iPhone") { IPhoneDemo() },
            DemoSection(name = "IPhone Picture", title = "iPhone with a picture") { IPhonePictureDemo() },
            DemoSection(name = "Android") { AndroidDemo() },
            DemoSection(name = "Android Picture", title = "Android with a picture") { AndroidPictureDemo() },
        ),
    ),
    GalleryDemo(
        name = "Comparison",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Comparison", title = "Before and after") { ComparisonDemo() },
            DemoSection(name = "Comparison Hover", title = "Follows the pointer") { ComparisonHoverDemo() },
            DemoSection(name = "Comparison Handle", title = "Own handle") { ComparisonHandleDemo() },
        ),
    ),
    GalleryDemo(
        name = "QR Code",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Qr Code", title = "QR code") { QrCodeDemo() },
            DemoSection(name = "Qr Code Levels", title = "Error correction") { QrCodeLevelsDemo() },
            DemoSection(name = "Qr Code Center", title = "With a center") { QrCodeCenterDemo() },
        ),
    ),
    GalleryDemo(
        name = "Image Zoom",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Image Zoom", title = "Image zoom") { ImageZoomDemo() },
            DemoSection(name = "Image Zoom Row", title = "Several pictures") { ImageZoomRowDemo() },
            DemoSection(name = "Image Zoom Frame", title = "In a frame") { ImageZoomFrameDemo() },
        ),
    ),
    GalleryDemo(
        name = "Signature Pad",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Signature Pad", title = "Signature pad") { SignaturePadDemo() },
            DemoSection(name = "Signature Pad Form", title = "In a form") { SignaturePadFormDemo() },
        ),
    ),
    GalleryDemo(
        name = "Image Cropper",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Image Cropper", title = "Image cropper") { ImageCropperDemo() },
            DemoSection(name = "Image Cropper Avatar", title = "Square crop with preview") { ImageCropperAvatarDemo() },
        ),
    ),
    GalleryDemo(
        name = "Video Player",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Video Player", title = "Video player") { VideoPlayerDemo() },
            DemoSection(name = "Video Player Captions", title = "With captions") { VideoPlayerCaptionsDemo() },
            DemoSection(name = "Video Playback", title = "With a real film") { VideoPlaybackDemo() },
            DemoSection(name = "Video Stills", title = "Still pictures") { VideoStillsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Conversation History",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Message Branch", title = "Versions of a message") { MessageBranchDemo() },
            DemoSection(
                name = "Message Branch Footer",
                title = "In the footer of a message",
            ) { MessageBranchFooterDemo() },
            DemoSection(name = "Checkpoint") { CheckpointDemo() },
            DemoSection(name = "Checkpoint States", title = "Labels and states") { CheckpointStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Data List",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Data List") { DataListDemo() },
            DemoSection(name = "Data List Vertical", title = "Vertical") { DataListVerticalDemo() },
            DemoSection(name = "Data List Card", title = "In a card") { DataListCardDemo() },
        ),
    ),
    GalleryDemo(
        name = "Commit",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Commit") { CommitDemo() },
            DemoSection(name = "Commit Files", title = "Changed files") { CommitFilesDemo() },
            DemoSection(name = "Commit History", title = "History") { CommitHistoryDemo() },
        ),
    ),
    GalleryDemo(
        name = "Copy Field",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Copy Field") { CopyFieldDemo() },
            DemoSection(name = "Copy Field Label", title = "With a label") { CopyFieldLabelDemo() },
            DemoSection(name = "Copy Field Button", title = "Copy button alone") { CopyFieldButtonDemo() },
        ),
    ),
    GalleryDemo(
        name = "Credit Card",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Credit Card") { CreditCardDemo() },
            DemoSection(name = "Credit Card State", title = "Controlled side") { CreditCardStateDemo() },
            DemoSection(name = "Credit Card Style", title = "Accent colors") { CreditCardStyleDemo() },
        ),
    ),
    GalleryDemo(
        name = "Dialog",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Dialog") { DialogDemo() },
            DemoSection(name = "Dialog Form", title = "Dialog · With a form") { DialogFormDemo() },
            DemoSection(name = "Dialog Scrollable", title = "Dialog · Long content") { DialogScrollableDemo() },
            DemoSection(
                name = "Dialog Custom Close",
                title = "Dialog · Custom close button",
            ) { DialogCustomCloseDemo() },
            DemoSection(name = "Alert Dialog") { AlertDialogDemo() },
            DemoSection(
                name = "Alert Dialog Destructive",
                title = "Alert Dialog · Destructive action",
            ) { AlertDialogDestructiveDemo() },
            DemoSection(name = "Alert Dialog Media", title = "Alert Dialog · With media") { AlertDialogMediaDemo() },
            DemoSection(name = "Alert Dialog Small", title = "Alert Dialog · Small size") { AlertDialogSmallDemo() },
            DemoSection(name = "Leave Dialog") { LeaveDialogDemo() },
        ),
    ),
    GalleryDemo(name = "Direction", category = GalleryCategory.Utilities) { DirectionDemo() },
    GalleryDemo(
        name = "Dock",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Dock") { DockDemo() },
            DemoSection(name = "Dock Magnification", title = "Magnification") { DockMagnificationDemo() },
            DemoSection(name = "Dock Launcher", title = "Launcher") { DockLauncherDemo() },
        ),
    ),
    GalleryDemo(
        name = "Documentation",
        category = GalleryCategory.Utilities,
        sections = listOf(
            DemoSection(name = "Guides") { GuidesDemo() },
            DemoSection(name = "Guides Rows", title = "Guides · Rows, dots and squares") { GuidesRowsDemo() },
            DemoSection(name = "Anatomy") { AnatomyDemo() },
            DemoSection(name = "Anatomy Straight", title = "Anatomy · Straight lines") { AnatomyStraightDemo() },
        ),
    ),
    GalleryDemo(
        name = "Drop Zone",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Drop Zone") { DropZoneDemo() },
            DemoSection(name = "Drop Zone Browse", title = "Click to browse") { DropZoneBrowseDemo() },
            DemoSection(name = "Drop Zone Links", title = "Text and links") { DropZoneLinksDemo() },
            DemoSection(name = "Drop Zone Limit", title = "Refusing content") { DropZoneLimitDemo() },
            DemoSection(name = "Drop Zone Disabled", title = "Disabled") { DropZoneDisabledDemo() },
            DemoSection(name = "Drop Zone Files", title = "File list") { DropZoneFilesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Editable",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Editable") { EditableDemo() },
            DemoSection(name = "Editable Controls", title = "With buttons") { EditableControlsDemo() },
            DemoSection(name = "Editable Double Click", title = "Double click") { EditableDoubleClickDemo() },
            DemoSection(name = "Editable Sizes", title = "Sizes and placeholder") { EditableSizesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Empty",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Empty") { EmptyDemo() },
            DemoSection(name = "Empty Actions", title = "With several actions") { EmptyActionsDemo() },
            DemoSection(name = "Empty Avatar", title = "With avatars") { EmptyAvatarDemo() },
            DemoSection(name = "Empty Search", title = "No results") { EmptySearchDemo() },
        ),
    ),
    GalleryDemo(
        name = "Environment Variables",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Environment Variables") { EnvironmentVariablesDemo() },
            DemoSection(
                name = "Environment Variables Unset",
                title = "Required and missing",
            ) { EnvironmentVariablesUnsetDemo() },
            DemoSection(
                name = "Environment Variables Shown",
                title = "Values shown",
            ) { EnvironmentVariablesShownDemo() },
        ),
    ),
    GalleryDemo(
        name = "Field",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Field") { FieldDemo() },
            DemoSection(name = "Field Horizontal", title = "Field · Horizontal") { FieldHorizontalDemo() },
            DemoSection(name = "Field Required", title = "Field · Required") { FieldRequiredDemo() },
            DemoSection(name = "Field Errors", title = "Field · Several errors") { FieldErrorsDemo() },
            DemoSection(name = "Field Separator", title = "Field · Separator") { FieldSeparatorDemo() },
            DemoSection(name = "Field Disabled", title = "Field · Disabled") { FieldDisabledDemo() },
            DemoSection(name = "Field Row", title = "Field · Side by side") { FieldRowDemo() },
            DemoSection(name = "Field Responsive", title = "Field · Responsive") { FieldResponsiveDemo() },
            DemoSection(name = "Label") { LabelDemo() },
            DemoSection(name = "Label Input", title = "Label · With input") { LabelInputDemo() },
            DemoSection(name = "Label Control", title = "Label · Clickable label") { LabelControlDemo() },
        ),
    ),
    GalleryDemo(
        name = "Fields",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Contour Art") { ContourArtDemo() },
            DemoSection(name = "Halftone Art") { HalftoneArtDemo() },
            DemoSection(name = "Low Poly Art") { LowPolyArtDemo() },
            DemoSection(name = "Ridge Art") { RidgeArtDemo() },
            DemoSection(name = "Voronoi Art") { VoronoiArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Frame",
        category = GalleryCategory.Media,
        sections = listOf(
            DemoSection(name = "Frame") { FrameDemo() },
            DemoSection(name = "Frame Stacked", title = "Stacked parts") { FrameStackedDemo() },
            DemoSection(name = "Frame Panels", title = "Several panels") { FramePanelsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Floating",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Floating") { FloatingDemo() },
            DemoSection(name = "Floating Placement", title = "Placements") { FloatingPlacementDemo() },
            DemoSection(name = "Floating Offset", title = "Inside a corner") { FloatingOffsetDemo() },
        ),
    ),
    GalleryDemo(
        name = "Floating Panel",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Floating Panel") { FloatingPanelDemo() },
            DemoSection(
                name = "Floating Panel State",
                title = "Size limits and a hoisted state",
            ) { FloatingPanelStateDemo() },
            DemoSection(name = "Floating Panel Controls", title = "Own header buttons") { FloatingPanelControlsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Geometry",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Isometric City Art") { IsometricCityArtDemo() },
            DemoSection(name = "Orbit Art") { OrbitArtDemo() },
            DemoSection(name = "Wireframe Art") { WireframeArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Gradients",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Gradient Art") { GradientArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Grids",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Flickering Grid Art") { FlickeringGridArtDemo() },
            DemoSection(name = "Grid Pattern Art") { GridPatternArtDemo() },
            DemoSection(name = "Matrix Art") { MatrixArtDemo() },
            DemoSection(name = "Retro Grid Art") { RetroGridArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Input",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Input") { InputDemo() },
            DemoSection(name = "Tags Input") { TagsInputDemo() },
            DemoSection(name = "Tags Input Limit", title = "Tags Input · Limit and check") { TagsInputLimitDemo() },
            DemoSection(name = "Tags Input Clear", title = "Tags Input · Clearable") { TagsInputClearDemo() },
            DemoSection(
                name = "Tags Input States",
                title = "Tags Input · Invalid and disabled",
            ) { TagsInputStatesDemo() },
            DemoSection(name = "Password Input", title = "Input · Password") { PasswordInputDemo() },
            DemoSection(name = "Number Input", title = "Input · Number") { NumberInputDemo() },
            DemoSection(name = "Number Input Step", title = "Input · Number with a step") { NumberInputStepDemo() },
            DemoSection(name = "Input Label", title = "Input · With label") { InputLabelDemo() },
            DemoSection(name = "Input States", title = "Input · States") { InputStatesDemo() },
            DemoSection(name = "Input Validation", title = "Input · Validation") { InputValidationDemo() },
            DemoSection(name = "Input Button", title = "Input · With button") { InputButtonDemo() },
            DemoSection(name = "Textarea") { TextareaDemo() },
            DemoSection(name = "Textarea Label", title = "Textarea · With label") { TextareaLabelDemo() },
            DemoSection(name = "Textarea States", title = "Textarea · States") { TextareaStatesDemo() },
            DemoSection(name = "Textarea Limit", title = "Textarea · Character limit") { TextareaLimitDemo() },
            DemoSection(name = "Textarea Button", title = "Textarea · With button") { TextareaButtonDemo() },
            DemoSection(name = "Input Group") { InputGroupDemo() },
            DemoSection(name = "Input Group Icons", title = "Input Group · With icons") { InputGroupIconsDemo() },
            DemoSection(name = "Input Group Buttons", title = "Input Group · With buttons") { InputGroupButtonsDemo() },
            DemoSection(name = "Input Group Textarea", title = "Input Group · Textarea") { InputGroupTextareaDemo() },
            DemoSection(name = "Input Group Label", title = "Input Group · With label") { InputGroupLabelDemo() },
            DemoSection(name = "Input Group States", title = "Input Group · States") { InputGroupStatesDemo() },
            DemoSection(name = "Input OTP") { InputOTPDemo() },
            DemoSection(name = "Input OTP Digits", title = "Input OTP · Digits only") { InputOTPDigitsDemo() },
            DemoSection(name = "Input OTP Label", title = "Input OTP · With label") { InputOTPLabelDemo() },
            DemoSection(name = "Input OTP Invalid", title = "Input OTP · Invalid") { InputOTPInvalidDemo() },
            DemoSection(name = "Input OTP Disabled", title = "Input OTP · Disabled") { InputOTPDisabledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Item",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Item") { ItemDemo() },
            DemoSection(name = "Item Variants", title = "Variants") { ItemVariantsDemo() },
            DemoSection(name = "Item Sizes", title = "Sizes") { ItemSizesDemo() },
            DemoSection(name = "Item Media", title = "With media") { ItemMediaDemo() },
            DemoSection(name = "Item Clickable", title = "Clickable") { ItemClickableDemo() },
        ),
    ),
    GalleryDemo(name = "Jobs", category = GalleryCategory.Utilities) { JobsDemo() },
    GalleryDemo(
        name = "Kbd",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Kbd") { KbdDemo() },
            DemoSection(name = "Kbd Shortcuts", title = "Shortcut list") { KbdShortcutsDemo() },
            DemoSection(name = "Kbd Icons", title = "With icons") { KbdIconsDemo() },
            DemoSection(name = "Kbd Button", title = "In a button") { KbdButtonDemo() },
        ),
    ),
    GalleryDemo(
        name = "Map",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Map") { MapDemo() },
            DemoSection(name = "Map Tiles", title = "Tiles from the application") { MapTilesDemo() },
            DemoSection(name = "Map Route", title = "Route with stops") { MapRouteDemo() },
        ),
    ),
    GalleryDemo(
        name = "Markdown",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Markdown") { MarkdownDemo() },
            DemoSection(name = "Markdown Streaming", title = "Text that arrives in pieces") { MarkdownStreamingDemo() },
            DemoSection(name = "Markdown Contents", title = "Long text with contents") { MarkdownContentsDemo() },
            DemoSection(name = "Markdown Extension", title = "Syntax of your own") { MarkdownExtensionDemo() },
        ),
    ),
    GalleryDemo(name = "Markdown Editor", category = GalleryCategory.Forms) { MarkdownEditorDemo() },
    GalleryDemo(
        name = "Formula",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Formula") { FormulaDemo() },
            DemoSection(name = "Formula Matrix", title = "Matrices, cases and aligned lines") { FormulaMatrixDemo() },
            DemoSection(name = "Formula Markdown", title = "In Markdown") { FormulaMarkdownDemo() },
        ),
    ),
    GalleryDemo(
        name = "Web View",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Web View") { WebViewDemo() },
            DemoSection(name = "Web View Bridge", title = "Talking to the application") { WebViewBridgeDemo() },
            DemoSection(name = "Web View Blocked", title = "An address nobody allowed") { WebViewBlockedDemo() },
        ),
    ),
    GalleryDemo(
        name = "Diagram",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Diagram") { DiagramDemo() },
            DemoSection(name = "Diagram State", title = "States") { DiagramStateDemo() },
            DemoSection(name = "Diagram Sequence", title = "Messages in their order") { DiagramSequenceDemo() },
            DemoSection(name = "Diagram Pie", title = "Shares") { DiagramPieDemo() },
            DemoSection(name = "Diagram Markdown", title = "In Markdown") { DiagramMarkdownDemo() },
        ),
    ),
    GalleryDemo(
        name = "Keyboard Table",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Keyboard Table") { KeyboardTableDemo() },
            DemoSection(name = "Keyboard Table Compact", title = "Compact") { KeyboardTableCompactDemo() },
            DemoSection(name = "Keyboard Table Card", title = "In a card") { KeyboardTableCardDemo() },
        ),
    ),
    GalleryDemo(
        name = "Type Table",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Type Table") { TypeTableDemo() },
            DemoSection(name = "Type Table Compact", title = "Compact") { TypeTableCompactDemo() },
        ),
    ),
    GalleryDemo(
        name = "File Tree",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "File Tree") { FileTreeDemo() },
            DemoSection(name = "File Tree Lazy", title = "Loaded when opened") { FileTreeLazyDemo() },
            DemoSection(name = "File Tree Editor", title = "Beside a preview") { FileTreeEditorDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tree View",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Tree View") { TreeViewDemo() },
            DemoSection(name = "Tree View Checks", title = "Check boxes") { TreeViewChecksDemo() },
            DemoSection(name = "Tree View Rename", title = "Several chosen, renamed") { TreeViewRenameDemo() },
        ),
    ),
    GalleryDemo(
        name = "Kanban",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Kanban") { KanbanDemo() },
            DemoSection(name = "Kanban Cards", title = "Own card content") { KanbanCardsDemo() },
            DemoSection(name = "Kanban Compact", title = "Compact") { KanbanCompactDemo() },
        ),
    ),
    GalleryDemo(
        name = "Gantt",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Gantt") { GanttDemo() },
            DemoSection(name = "Gantt Range", title = "Days, months, quarters") { GanttRangeDemo() },
        ),
    ),
    GalleryDemo(name = "Layers", category = GalleryCategory.Motion) { LayersDemo() },
    GalleryDemo(
        name = "Lines",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Beams Art") { BeamsArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Listbox",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Listbox") { ListboxDemo() },
            DemoSection(name = "Listbox Multiple", title = "Several options") { ListboxMultipleDemo() },
            DemoSection(name = "Listbox Groups", title = "Groups, icons and shortcuts") { ListboxGroupsDemo() },
            DemoSection(name = "Listbox Grid", title = "Grid") { ListboxGridDemo() },
        ),
    ),
    GalleryDemo(
        name = "Lists",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Sortable List") { SortableListDemo() },
            DemoSection(name = "Sortable List Groups", title = "Sortable List · Groups") { SortableListGroupsDemo() },
            DemoSection(
                name = "Sortable List Rank",
                title = "Sortable List · Own handle and rows",
            ) { SortableListRankDemo() },
            DemoSection(name = "Pin List") { PinListDemo() },
            DemoSection(name = "Pin List Labels", title = "Pin List · Own labels and icons") { PinListLabelsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Link Overlay",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Link Overlay") { LinkOverlayDemo() },
            DemoSection(name = "Link Overlay Actions", title = "With controls of its own") { LinkOverlayActionsDemo() },
            DemoSection(name = "Link Overlay List", title = "A list of links") { LinkOverlayListDemo() },
        ),
    ),
    GalleryDemo(
        name = "Marker",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Marker") { MarkerDemo() },
            DemoSection(name = "Marker Icon", title = "With icon") { MarkerIconDemo() },
            DemoSection(name = "Marker Feed", title = "In a conversation") { MarkerFeedDemo() },
        ),
    ),
    GalleryDemo(
        name = "Marquee",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Marquee") { MarqueeDemo() },
            DemoSection(name = "Marquee Vertical", title = "In columns") { MarqueeVerticalDemo() },
            DemoSection(name = "Marquee Pause", title = "With a pause button") { MarqueePauseDemo() },
        ),
    ),
    GalleryDemo(
        name = "Ticker",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Ticker") { TickerDemo() },
            DemoSection(name = "Ticker Live", title = "Rolling digits") { TickerLiveDemo() },
            DemoSection(name = "Ticker Tape", title = "In a marquee") { TickerTapeDemo() },
        ),
    ),
    GalleryDemo(
        name = "Motion Highlight",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Motion Highlight") { MotionHighlightDemo() },
            DemoSection(name = "Motion Highlight List", title = "In a list") { MotionHighlightListDemo() },
        ),
    ),
    GalleryDemo(
        name = "Animated Beam",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Animated Beam") { AnimatedBeamDemo() },
            DemoSection(name = "Animated Beam Hub", title = "Into one hub") { AnimatedBeamHubDemo() },
        ),
    ),
    GalleryDemo(
        name = "Animated Cursor",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Animated Cursor") { AnimatedCursorDemo() },
            DemoSection(name = "Animated Cursor Pause", title = "With a pause button") { AnimatedCursorPauseDemo() },
        ),
    ),
    GalleryDemo(
        name = "Cursor",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Cursor") { CursorDemo() },
            DemoSection(name = "Cursor Tag", title = "Name tag only") { CursorTagDemo() },
        ),
    ),
    GalleryDemo(
        name = "Animated Tooltip",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Animated Tooltip") { AnimatedTooltipDemo() },
            DemoSection(name = "Animated Tooltip Sizes", title = "Sizes") { AnimatedTooltipSizesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Animated Testimonials",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Animated Testimonials") { AnimatedTestimonialsDemo() },
            DemoSection(
                name = "Animated Testimonials Pause",
                title = "With a stop button",
            ) { AnimatedTestimonialsPauseDemo() },
        ),
    ),
    GalleryDemo(
        name = "Hello Effect",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Hello Effect") { HelloEffectDemo() },
            DemoSection(name = "Hello Effect Welcome", title = "On a welcome page") { HelloEffectWelcomeDemo() },
        ),
    ),
    GalleryDemo(
        name = "Pixel Image",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Pixel Image") { PixelImageDemo() },
            DemoSection(name = "Pixel Image Order", title = "Orders") { PixelImageOrderDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tilt Card",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Tilt Card") { TiltCardDemo() },
            DemoSection(name = "Tilt Card Grid", title = "Gentle tilt in a row") { TiltCardGridDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tilt Pin",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Tilt Pin") { TiltPinDemo() },
            DemoSection(name = "Tilt Pin Focus", title = "Raised by the focus inside") { TiltPinFocusDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tilt Marquee",
        category = GalleryCategory.Effects,
        sections = listOf(
            DemoSection(name = "Tilt Marquee") { TiltMarqueeDemo() },
            DemoSection(name = "Tilt Marquee Flat", title = "Without the tilt") { TiltMarqueeFlatDemo() },
        ),
    ),
    GalleryDemo(
        name = "Menu",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Dropdown Menu") { DropdownMenuDemo() },
            DemoSection(
                name = "Dropdown Menu Icons",
                title = "Dropdown Menu · Icons, shortcuts and states",
            ) { DropdownMenuIconsDemo() },
            DemoSection(
                name = "Dropdown Menu Checkbox",
                title = "Dropdown Menu · Checkbox items",
            ) { DropdownMenuCheckboxDemo() },
            DemoSection(
                name = "Dropdown Menu Radio",
                title = "Dropdown Menu · Radio items",
            ) { DropdownMenuRadioDemo() },
            DemoSection(
                name = "Dropdown Menu Placement",
                title = "Dropdown Menu · On an icon button",
            ) { DropdownMenuPlacementDemo() },
            DemoSection(name = "Context Menu") { ContextMenuDemo() },
            DemoSection(
                name = "Context Menu Icons",
                title = "Context Menu · Icons, shortcuts and states",
            ) { ContextMenuIconsDemo() },
            DemoSection(
                name = "Context Menu Checkable",
                title = "Context Menu · Checkbox and radio items",
            ) { ContextMenuCheckableDemo() },
            DemoSection(name = "Context Menu List", title = "Context Menu · On list rows") { ContextMenuListDemo() },
            DemoSection(name = "Menubar") { MenubarDemo() },
            DemoSection(name = "Menubar Plain", title = "Menubar · Without a border") { MenubarPlainDemo() },
            DemoSection(name = "Menubar Shortcuts", title = "Menubar · Shortcuts and icons") { MenubarShortcutsDemo() },
            DemoSection(
                name = "Menubar Checkable",
                title = "Menubar · Checkbox and radio items",
            ) { MenubarCheckableDemo() },
            DemoSection(
                name = "Menubar Disabled",
                title = "Menubar · Disabled menus and items",
            ) { MenubarDisabledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Message",
        category = GalleryCategory.Conversation,
        sections = listOf(
            DemoSection(name = "Message") { MessageDemo() },
            DemoSection(name = "Message Thread", title = "Message · Several bubbles") { MessageThreadDemo() },
            DemoSection(name = "Message Actions", title = "Message · With actions") { MessageActionsDemo() },
            DemoSection(name = "Message Assistant", title = "Message · Assistant answer") { MessageAssistantDemo() },
            DemoSection(name = "Bubble") { BubbleDemo() },
            DemoSection(name = "Bubble Variants", title = "Bubble · Variants") { BubbleVariantsDemo() },
            DemoSection(name = "Bubble Parts", title = "Bubble · Several parts") { BubblePartsDemo() },
            DemoSection(name = "Bubble Reactions", title = "Bubble · Reactions") { BubbleReactionsDemo() },
            DemoSection(name = "Message Scroller") { MessageScrollerDemo() },
            DemoSection(name = "Attachment") { AttachmentDemo() },
        ),
    ),
    GalleryDemo(name = "Motion Playground", category = GalleryCategory.Motion) { MotionPlaygroundDemo() },
    GalleryDemo(
        name = "Navigation Bars",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Bottom Navigation") { BottomNavigationDemo() },
            DemoSection(
                name = "Bottom Navigation Badges",
                title = "Bottom Navigation · Badges",
            ) { BottomNavigationBadgesDemo() },
            DemoSection(
                name = "Bottom Navigation Screen",
                title = "Bottom Navigation · Screen",
            ) { BottomNavigationScreenDemo() },
            DemoSection(name = "Menu Dock") { MenuDockDemo() },
            DemoSection(name = "Menu Dock Vertical", title = "Menu Dock · Vertical") { MenuDockVerticalDemo() },
            DemoSection(name = "Menu Dock Sizes", title = "Menu Dock · Sizes") { MenuDockSizesDemo() },
            DemoSection(name = "Limelight Nav") { LimelightNavDemo() },
            DemoSection(name = "Limelight Nav Icons", title = "Limelight Nav · Icons") { LimelightNavIconsDemo() },
            DemoSection(name = "Limelight Nav Panel", title = "Limelight Nav · Panel") { LimelightNavPanelDemo() },
        ),
    ),
    GalleryDemo(
        name = "Navigation Menu",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Navigation Menu") { NavigationMenuDemo() },
            DemoSection(
                name = "Navigation Menu Links",
                title = "Navigation Menu · Links",
            ) { NavigationMenuLinksDemo() },
            DemoSection(
                name = "Navigation Menu Panel",
                title = "Navigation Menu · Panel with descriptions",
            ) { NavigationMenuPanelDemo() },
            DemoSection(
                name = "Navigation Menu Actions",
                title = "Navigation Menu · With a menu",
            ) { NavigationMenuActionsDemo() },
            DemoSection(name = "Navigation Menu Bar") { NavigationMenuBarDemo() },
        ),
    ),
    GalleryDemo(
        name = "Open in Chat",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Open In Chat", title = "Open in chat") { OpenInChatDemo() },
            DemoSection(name = "Open In Chat Trigger", title = "A button of one's own") { OpenInChatTriggerDemo() },
        ),
    ),
    GalleryDemo(name = "Outlet", category = GalleryCategory.Navigation) { OutletDemo() },
    GalleryDemo(
        name = "Package Info",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Package Info") { PackageInfoDemo() },
            DemoSection(name = "Package Info Changes", title = "Kinds of change") { PackageInfoChangesDemo() },
            DemoSection(
                name = "Package Info Dependencies",
                title = "With dependencies",
            ) { PackageInfoDependenciesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Pagination",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Pagination") { PaginationDemo() },
            DemoSection(name = "Pagination Range", title = "Many pages") { PaginationRangeDemo() },
            DemoSection(name = "Pagination Simple", title = "Previous and next only") { PaginationSimpleDemo() },
            DemoSection(name = "Pagination List", title = "Paging a list") { PaginationListDemo() },
        ),
    ),
    GalleryDemo(
        name = "Particles",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Bokeh Art") { BokehArtDemo() },
            DemoSection(name = "Flow Field Art") { FlowFieldArtDemo() },
            DemoSection(name = "Meteors Art") { MeteorsArtDemo() },
            DemoSection(name = "Particles Art") { ParticlesArtDemo() },
            DemoSection(name = "Starfield Art") { StarfieldArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Pickers",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Model Selector", title = "Choosing a model") { ModelSelectorDemo() },
            DemoSection(
                name = "Model Selector Descriptions",
                title = "Descriptions and keywords",
            ) { ModelSelectorDescriptionsDemo() },
            DemoSection(name = "Voice Selector", title = "Choosing a voice") { VoiceSelectorDemo() },
            DemoSection(name = "Voice Selector Samples", title = "Playing samples") { VoiceSelectorSamplesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Popover",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Popover") { PopoverDemo() },
            DemoSection(name = "Popover Form", title = "Popover · With a form") { PopoverFormDemo() },
            DemoSection(name = "Popover Side", title = "Popover · Sides") { PopoverSideDemo() },
            DemoSection(name = "Popover Align", title = "Popover · Alignment") { PopoverAlignDemo() },
            DemoSection(name = "Hover Card") { HoverCardDemo() },
            DemoSection(name = "Hover Card Profile", title = "Hover Card · Profile") { HoverCardProfileDemo() },
            DemoSection(name = "Hover Card Side", title = "Hover Card · Sides") { HoverCardSideDemo() },
        ),
    ),
    GalleryDemo(
        name = "Progress",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Progress") { ProgressDemo() },
            DemoSection(name = "Circular Progress", title = "Progress · Circular") { CircularProgressDemo() },
            DemoSection(
                name = "Progress Indeterminate",
                title = "Progress · Indeterminate",
            ) { ProgressIndeterminateDemo() },
            DemoSection(name = "Progress List", title = "Progress · Several values") { ProgressListDemo() },
            DemoSection(name = "Progress Controlled", title = "Progress · Controlled") { ProgressControlledDemo() },
            DemoSection(name = "Spinner") { SpinnerDemo() },
            DemoSection(name = "Spinner Sizes", title = "Spinner · Sizes") { SpinnerSizesDemo() },
            DemoSection(name = "Spinner Button", title = "Spinner · In a button") { SpinnerButtonDemo() },
            DemoSection(name = "Spinner Item", title = "Spinner · In an item") { SpinnerItemDemo() },
            DemoSection(name = "Skeleton") { SkeletonDemo() },
            DemoSection(name = "Skeleton Profile", title = "Skeleton · Profile") { SkeletonProfileDemo() },
            DemoSection(name = "Skeleton Media", title = "Skeleton · Image and text") { SkeletonMediaDemo() },
            DemoSection(name = "Skeleton Loading", title = "Skeleton · Loading state") { SkeletonLoadingDemo() },
        ),
    ),
    GalleryDemo(
        name = "Prompt Input",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Prompt Input", title = "Writing to an assistant") { PromptInputDemo() },
            DemoSection(name = "Prompt Input Attachments", title = "Attachments") { PromptInputAttachmentsDemo() },
            DemoSection(
                name = "Prompt Input States",
                title = "Sending, answering and errors",
            ) { PromptInputStatesDemo() },
            DemoSection(name = "Suggestion", title = "Suggestions") { SuggestionDemo() },
            DemoSection(name = "Suggestion Composer", title = "Filling the composer") { SuggestionComposerDemo() },
        ),
    ),
    GalleryDemo(
        name = "Prose",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Prose") { ProseDemo() },
            DemoSection(name = "Prose Lists", title = "Lists, quote and rule") { ProseListsDemo() },
            DemoSection(name = "Prose Code", title = "Code") { ProseCodeDemo() },
        ),
    ),
    GalleryDemo(name = "Questionnaire", category = GalleryCategory.Conversation) { QuestionnaireDemo() },
    GalleryDemo(
        name = "Queue",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Queue", title = "Messages and todos") { QueueDemo() },
            DemoSection(name = "Queue Attachments", title = "Descriptions and attachments") { QueueAttachmentsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Radio Group",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Radio Group") { RadioGroupDemo() },
            DemoSection(name = "Radio Group Horizontal", title = "Horizontal") { RadioGroupHorizontalDemo() },
            DemoSection(name = "Radio Group Description", title = "With descriptions") { RadioGroupDescriptionDemo() },
            DemoSection(name = "Radio Group Disabled", title = "Disabled option") { RadioGroupDisabledDemo() },
            DemoSection(name = "Radio Group Validation", title = "Validation") { RadioGroupValidationDemo() },
        ),
    ),
    GalleryDemo(
        name = "Rating",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Rating") { RatingDemo() },
            DemoSection(name = "Rating Half", title = "Half stars") { RatingHalfDemo() },
            DemoSection(name = "Rating Display", title = "Read only") { RatingDisplayDemo() },
        ),
    ),
    GalleryDemo(
        name = "Resizable",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Resizable") { ResizableDemo() },
            DemoSection(name = "Resizable Split", title = "Two panels") { ResizableSplitDemo() },
            DemoSection(name = "Resizable Vertical", title = "Vertical") { ResizableVerticalDemo() },
            DemoSection(name = "Resizable Collapsible", title = "Collapsible panel") { ResizableCollapsibleDemo() },
        ),
    ),
    GalleryDemo(
        name = "Sandbox",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Sandbox") { SandboxDemo() },
            DemoSection(name = "Sandbox Failed", title = "A failed run") { SandboxFailedDemo() },
            DemoSection(name = "Sandbox States", title = "Every state") { SandboxStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Sandbox Run",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Sandbox Run") { SandboxRunDemo() },
            DemoSection(name = "Sandbox Run Failed", title = "A failed run") { SandboxRunFailedDemo() },
            DemoSection(name = "Sandbox Run Idle", title = "Not started") { SandboxRunIdleDemo() },
        ),
    ),
    GalleryDemo(
        name = "Scene Presets",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Skyline") { SkylineDemo() },
            DemoSection(name = "Orbits") { OrbitsDemo() },
            DemoSection(name = "Signal") { SignalDemo() },
            DemoSection(name = "Topography") { TopographyDemo() },
            DemoSection(name = "Maze") { MazeDemo() },
            DemoSection(name = "Composition") { CompositionDemo() },
            DemoSection(name = "Halftone") { HalftoneDemo() },
            DemoSection(name = "Flow") { FlowDemo() },
        ),
    ),
    GalleryDemo(
        name = "Schema Display",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Schema Display") { SchemaDisplayDemo() },
            DemoSection(name = "Schema Display Request", title = "Request body") { SchemaDisplayRequestDemo() },
            DemoSection(name = "Schema Display Methods", title = "Methods") { SchemaDisplayMethodsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Scroll Area",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Scroll Area") { ScrollAreaDemo() },
            DemoSection(name = "Scroll Area Vertical", title = "Vertical") { ScrollAreaVerticalDemo() },
            DemoSection(name = "Scroll Area Horizontal", title = "Horizontal") { ScrollAreaHorizontalDemo() },
            DemoSection(name = "Scroll Area Lazy", title = "Lazy list") { ScrollAreaLazyDemo() },
        ),
    ),
    GalleryDemo(
        name = "Segment Group",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Segment Group") { SegmentGroupDemo() },
            DemoSection(name = "Segment Group Underline", title = "Underline") { SegmentGroupUnderlineDemo() },
            DemoSection(name = "Segment Group Sizes", title = "Sizes") { SegmentGroupSizesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Select",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Select") { SelectDemo() },
            DemoSection(name = "Select Sizes", title = "Select · Sizes") { SelectSizesDemo() },
            DemoSection(name = "Select Groups", title = "Select · Groups and separators") { SelectGroupsDemo() },
            DemoSection(name = "Select Label", title = "Select · With label") { SelectLabelDemo() },
            DemoSection(name = "Select States", title = "Select · States") { SelectStatesDemo() },
            DemoSection(name = "Select Values", title = "Select · Typed values") { SelectValuesDemo() },
            DemoSection(name = "Native Select") { NativeSelectDemo() },
            DemoSection(name = "Native Select Sizes", title = "Native Select · Sizes") { NativeSelectSizesDemo() },
            DemoSection(name = "Native Select Groups", title = "Native Select · Groups") { NativeSelectGroupsDemo() },
            DemoSection(name = "Native Select Label", title = "Native Select · With label") { NativeSelectLabelDemo() },
            DemoSection(name = "Native Select States", title = "Native Select · States") { NativeSelectStatesDemo() },
            DemoSection(name = "Combobox") { ComboboxDemo() },
            DemoSection(name = "Combobox Label", title = "Combobox · With label") { ComboboxLabelDemo() },
            DemoSection(name = "Combobox Values", title = "Combobox · Typed items") { ComboboxValuesDemo() },
            DemoSection(name = "Combobox Button", title = "Combobox · With button") { ComboboxButtonDemo() },
            DemoSection(name = "Autocomplete") { AutocompleteDemo() },
            DemoSection(
                name = "Autocomplete First Match",
                title = "Autocomplete · First match",
            ) { AutocompleteFirstMatchDemo() },
            DemoSection(
                name = "Autocomplete No Match",
                title = "Autocomplete · No match",
            ) { AutocompleteNoMatchDemo() },
        ),
    ),
    GalleryDemo(
        name = "Separator",
        category = GalleryCategory.Layout,
        sections = listOf(
            DemoSection(name = "Separator") { SeparatorDemo() },
            DemoSection(name = "Separator List", title = "In a list") { SeparatorListDemo() },
            DemoSection(name = "Separator Label", title = "With a label") { SeparatorLabelDemo() },
            DemoSection(name = "Separator Toolbar", title = "In a toolbar") { SeparatorToolbarDemo() },
        ),
    ),
    GalleryDemo(
        name = "Shaders",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Grain Art") { GrainArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Sheet",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Sheet") { SheetDemo() },
            DemoSection(name = "Sheet Form", title = "Sheet · With a form") { SheetFormDemo() },
            DemoSection(name = "Sheet Size", title = "Sheet · Custom size") { SheetSizeDemo() },
            DemoSection(
                name = "Sheet Navigation",
                title = "Sheet · Navigation on the start side",
            ) { SheetNavigationDemo() },
            DemoSection(name = "Drawer") { DrawerDemo() },
            DemoSection(name = "Drawer Goal", title = "Drawer · With controls") { DrawerGoalDemo() },
            DemoSection(name = "Drawer Snap Points", title = "Drawer · Snap points") { DrawerSnapPointsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Shell",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Sidebar Shell") { SidebarShellDemo() },
            DemoSection(name = "Tabbed Shell") { TabbedShellDemo() },
            DemoSection(name = "Plain Shell") { PlainShellDemo() },
        ),
    ),
    GalleryDemo(name = "Secrets", category = GalleryCategory.Utilities) { SecretsDemo() },
    GalleryDemo(name = "Shortcuts", category = GalleryCategory.Utilities) { ShortcutsDemo() },
    GalleryDemo(
        name = "Sidebar",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Sidebar") { SidebarDemo() },
            DemoSection(name = "Sidebar Groups", title = "Sidebar · Groups and menu buttons") { SidebarGroupsDemo() },
            DemoSection(name = "Sidebar Variant", title = "Sidebar · Variants") { SidebarVariantDemo() },
            DemoSection(name = "Sidebar End", title = "Sidebar · End side with a rail") { SidebarEndDemo() },
            DemoSection(name = "Sidebar Search", title = "Sidebar · With search") { SidebarSearchDemo() },
            DemoSection(name = "Menu Sidebar") { MenuSidebarDemo() },
        ),
    ),
    GalleryDemo(
        name = "Skip Nav",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Skip Nav") { SkipNavDemo() },
            DemoSection(name = "Skip Nav Text", title = "Own text") { SkipNavTextDemo() },
        ),
    ),
    GalleryDemo(
        name = "Slider",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Slider") { SliderDemo() },
            DemoSection(name = "Angle Slider", title = "Slider · Angle") { AngleSliderDemo() },
            DemoSection(
                name = "Angle Slider Ticks",
                title = "Slider · Angle · Tick marks and steps",
            ) { AngleSliderTicksDemo() },
            DemoSection(
                name = "Angle Slider Heading",
                title = "Slider · Angle · Own center",
            ) { AngleSliderHeadingDemo() },
            DemoSection(
                name = "Angle Slider Disabled",
                title = "Slider · Angle · Disabled",
            ) { AngleSliderDisabledDemo() },
            DemoSection(name = "Circular Slider", title = "Slider · Circular") { CircularSliderDemo() },
            DemoSection(
                name = "Circular Slider Sizes",
                title = "Slider · Circular · Sizes",
            ) { CircularSliderSizesDemo() },
            DemoSection(
                name = "Circular Slider Thermostat",
                title = "Slider · Circular · Thermostat",
            ) { CircularSliderThermostatDemo() },
            DemoSection(
                name = "Circular Slider Disabled",
                title = "Slider · Circular · Disabled",
            ) { CircularSliderDisabledDemo() },
            DemoSection(name = "Slider Label", title = "With label and value") { SliderLabelDemo() },
            DemoSection(name = "Slider Steps", title = "Steps") { SliderStepsDemo() },
            DemoSection(name = "Slider Range", title = "Range") { SliderRangeDemo() },
            DemoSection(name = "Slider Vertical", title = "Vertical") { SliderVerticalDemo() },
            DemoSection(name = "Slider Disabled", title = "Disabled") { SliderDisabledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Stack Trace",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Stack Trace") { StackTraceDemo() },
            DemoSection(name = "Stack Trace Library", title = "Frames of libraries") { StackTraceLibraryDemo() },
            DemoSection(name = "Stack Trace Open", title = "Opening a frame") { StackTraceOpenDemo() },
        ),
    ),
    GalleryDemo(
        name = "Status",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Status", title = "Tones") { StatusDemo() },
            DemoSection(name = "Status Live", title = "Pulsing") { StatusLiveDemo() },
        ),
    ),
    GalleryDemo(
        name = "Steps",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Steps") { StepsDemo() },
            DemoSection(name = "Steps Buttons", title = "Linear, with buttons") { StepsButtonsDemo() },
            DemoSection(name = "Steps Vertical", title = "Vertical") { StepsVerticalDemo() },
            DemoSection(name = "Steps Small", title = "Small, with an own indicator") { StepsSmallDemo() },
        ),
    ),
    GalleryDemo(
        name = "Switch",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Switch") { SwitchDemo() },
            DemoSection(name = "Switch Sizes", title = "Sizes") { SwitchSizesDemo() },
            DemoSection(name = "Switch States", title = "States") { SwitchStatesDemo() },
            DemoSection(name = "Switch Description", title = "With description") { SwitchDescriptionDemo() },
            DemoSection(name = "Switch Settings", title = "Settings list") { SwitchSettingsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Table",
        category = GalleryCategory.Data,
        sections = listOf(
            DemoSection(name = "Table") { TableDemo() },
            DemoSection(name = "Table Footer", title = "Table · With footer") { TableFooterDemo() },
            DemoSection(name = "Table Selection", title = "Table · Selectable rows") { TableSelectionDemo() },
            DemoSection(name = "Table Cells", title = "Table · Badges and actions") { TableCellsDemo() },
            DemoSection(name = "Data Table") { DataTableDemo() },
            DemoSection(name = "Data Table Sorting", title = "Data Table · Sorting") { DataTableSortingDemo() },
            DemoSection(name = "Data Table Filter", title = "Data Table · Filtering") { DataTableFilterDemo() },
            DemoSection(
                name = "Data Table Pagination",
                title = "Data Table · Pagination",
            ) { DataTablePaginationDemo() },
            DemoSection(
                name = "Data Table Columns",
                title = "Data Table · Column visibility",
            ) { DataTableColumnsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Table of Contents",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Table Of Contents", title = "Table of Contents") { TableOfContentsDemo() },
            DemoSection(name = "Table Of Contents Page", title = "Page") { TableOfContentsPageDemo() },
            DemoSection(name = "Table Of Contents Plain", title = "Own title") { TableOfContentsPlainDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tabs",
        category = GalleryCategory.Navigation,
        sections = listOf(
            DemoSection(name = "Tabs") { TabsDemo() },
            DemoSection(name = "Tabs Line", title = "Tabs · Line variant") { TabsLineDemo() },
            DemoSection(name = "Tabs Vertical", title = "Tabs · Vertical") { TabsVerticalDemo() },
            DemoSection(name = "Tabs Icons", title = "Tabs · Icons and a disabled tab") { TabsIconsDemo() },
            DemoSection(name = "Tabs Form", title = "Tabs · With forms") { TabsFormDemo() },
            DemoSection(name = "Tabs Kept", title = "Tabs · Kept content") { TabsKeptDemo() },
            DemoSection(name = "Section Tabs") { SectionTabsDemo() },
        ),
    ),
    GalleryDemo(
        name = "Terminal",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Terminal") { TerminalDemo() },
            DemoSection(name = "Terminal Stream", title = "Streaming output") { TerminalStreamDemo() },
            DemoSection(name = "Terminal Input", title = "Commands") { TerminalInputDemo() },
        ),
    ),
    GalleryDemo(
        name = "Test Results",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Test Results") { TestResultsDemo() },
            DemoSection(name = "Test Results Passing", title = "All passed") { TestResultsPassingDemo() },
            DemoSection(name = "Test Results Skipped", title = "Skipped tests") { TestResultsSkippedDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tiling",
        category = GalleryCategory.Motion,
        sections = listOf(
            DemoSection(name = "Bauhaus Art") { BauhausArtDemo() },
            DemoSection(name = "Checker Morph Art") { CheckerMorphArtDemo() },
            DemoSection(name = "Hex Flip Art") { HexFlipArtDemo() },
            DemoSection(name = "Truchet Art") { TruchetArtDemo() },
            DemoSection(name = "Weave Art") { WeaveArtDemo() },
        ),
    ),
    GalleryDemo(
        name = "Time",
        category = GalleryCategory.Feedback,
        sections = listOf(
            DemoSection(name = "Timer") { TimerDemo() },
            DemoSection(name = "Timer Stopwatch", title = "Timer · Stopwatch") { TimerStopwatchDemo() },
            DemoSection(name = "Timer Launch", title = "Timer · Days until a date") { TimerLaunchDemo() },
            DemoSection(name = "Timer Sizes", title = "Timer · Sizes") { TimerSizesDemo() },
            DemoSection(name = "Relative Time") { RelativeTimeDemo() },
            DemoSection(
                name = "Relative Time Minutes",
                title = "Relative Time · Without seconds",
            ) { RelativeTimeMinutesDemo() },
            DemoSection(name = "Relative Time Team", title = "Relative Time · Own rows") { RelativeTimeTeamDemo() },
        ),
    ),
    GalleryDemo(
        name = "Toast",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Toast") { ToastDemo() },
            DemoSection(name = "Toast Type", title = "Types") { ToastTypeDemo() },
            DemoSection(name = "Toast Action", title = "With an action") { ToastActionDemo() },
            DemoSection(name = "Toast Position", title = "Positions") { ToastPositionDemo() },
            DemoSection(name = "Toast Task", title = "Loading task") { ToastTaskDemo() },
        ),
    ),
    GalleryDemo(
        name = "Toggle",
        category = GalleryCategory.Forms,
        sections = listOf(
            DemoSection(name = "Toggle") { ToggleDemo() },
            DemoSection(name = "Toggle Sizes", title = "Toggle · Sizes") { ToggleSizesDemo() },
            DemoSection(name = "Toggle Icons", title = "Toggle · With icons") { ToggleIconsDemo() },
            DemoSection(name = "Toggle Disabled", title = "Toggle · Disabled") { ToggleDisabledDemo() },
            DemoSection(name = "Toggle Group") { ToggleGroupDemo() },
            DemoSection(
                name = "Toggle Group Multiple",
                title = "Toggle Group · Multiple selection",
            ) { ToggleGroupMultipleDemo() },
            DemoSection(
                name = "Toggle Group Joined",
                title = "Toggle Group · Joined outline",
            ) { ToggleGroupJoinedDemo() },
            DemoSection(name = "Toggle Group Icons", title = "Toggle Group · Icons only") { ToggleGroupIconsDemo() },
            DemoSection(name = "Toggle Group Sizes", title = "Toggle Group · Sizes") { ToggleGroupSizesDemo() },
            DemoSection(
                name = "Toggle Group Vertical",
                title = "Toggle Group · Vertical",
            ) { ToggleGroupVerticalDemo() },
            DemoSection(
                name = "Toggle Group Disabled",
                title = "Toggle Group · Disabled option",
            ) { ToggleGroupDisabledDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tooltip",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Tooltip") { TooltipDemo() },
            DemoSection(name = "Hint") { HintDemo() },
            DemoSection(name = "Hint Shortcut", title = "Hint · With shortcut") { HintShortcutDemo() },
            DemoSection(name = "Hint Side", title = "Hint · Sides") { HintSideDemo() },
            DemoSection(name = "Toggle Tooltip") { ToggleTooltipDemo() },
            DemoSection(name = "Toggle Tooltip Link", title = "Toggle Tooltip · With link") { ToggleTooltipLinkDemo() },
            DemoSection(
                name = "Toggle Tooltip Field",
                title = "Toggle Tooltip · In a field",
            ) { ToggleTooltipFieldDemo() },
            DemoSection(name = "Tooltip Side", title = "Sides") { TooltipSideDemo() },
            DemoSection(name = "Tooltip Icon Button", title = "On icon buttons") { TooltipIconButtonDemo() },
            DemoSection(name = "Tooltip Shortcut", title = "With a shortcut") { TooltipShortcutDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tour",
        category = GalleryCategory.Overlays,
        sections = listOf(
            DemoSection(name = "Tour") { TourDemo() },
            DemoSection(name = "Tour Welcome", title = "A step without a target") { TourWelcomeDemo() },
            DemoSection(name = "Tour Panel", title = "Own panel content") { TourPanelDemo() },
        ),
    ),
    GalleryDemo(
        name = "Trace",
        category = GalleryCategory.Conversation,
        sections = listOf(
            DemoSection(name = "Trace") { TraceDemo() },
            DemoSection(name = "Trace Status", title = "Statuses") { TraceStatusDemo() },
            DemoSection(name = "Trace Icons", title = "With icons") { TraceIconsDemo() },
            DemoSection(name = "Trace Progress", title = "Step by step") { TraceProgressDemo() },
        ),
    ),
    GalleryDemo(
        name = "Artifacts",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Artifact", title = "Document") { ArtifactDemo() },
            DemoSection(name = "Artifact Code", title = "Code") { ArtifactCodeDemo() },
            DemoSection(name = "Generated Image", title = "Generated image") { GeneratedImageDemo() },
            DemoSection(
                name = "Generated Image States",
                title = "While it is generated",
            ) { GeneratedImageStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Context",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Context", title = "Context window") { ContextDemo() },
            DemoSection(name = "Context States", title = "Filling up") { ContextStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Speech",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Transcription", title = "Transcript") { TranscriptionDemo() },
            DemoSection(name = "Transcription Speakers", title = "With speakers") { TranscriptionSpeakersDemo() },
            DemoSection(name = "Speech Input", title = "Dictation") { SpeechInputDemo() },
            DemoSection(name = "Speech Input States", title = "States") { SpeechInputStatesDemo() },
            DemoSection(name = "Mic Selector", title = "Microphone") { MicSelectorDemo() },
            DemoSection(name = "Mic Selector Permission", title = "Asking for access") { MicSelectorPermissionDemo() },
        ),
    ),
    GalleryDemo(
        name = "Persona",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Persona") { PersonaDemo() },
            DemoSection(name = "Persona States", title = "Every state") { PersonaStatesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Canvas",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Canvas", title = "Agent flow") { CanvasDemo() },
            DemoSection(name = "Canvas Edges", title = "Edge kinds") { CanvasEdgesDemo() },
        ),
    ),
    GalleryDemo(
        name = "Sources",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Sources") { SourcesDemo() },
            DemoSection(name = "Sources Answer", title = "Below an answer") { SourcesAnswerDemo() },
            DemoSection(name = "Inline Citation", title = "Inline citations") { InlineCitationDemo() },
            DemoSection(name = "Inline Citation Open", title = "Opening a source") { InlineCitationOpenDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tasks",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Task") { TaskDemo() },
            DemoSection(name = "Task Steps", title = "Several tasks") { TaskStepsDemo() },
            DemoSection(name = "Plan") { PlanDemo() },
            DemoSection(name = "Plan Streaming", title = "Plan while it streams") { PlanStreamingDemo() },
        ),
    ),
    GalleryDemo(
        name = "Reasoning",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Reasoning", title = "Streaming") { ReasoningDemo() },
            DemoSection(name = "Reasoning Done", title = "Done") { ReasoningDoneDemo() },
            DemoSection(name = "Chain Of Thought", title = "Chain of thought") { ChainOfThoughtDemo() },
            DemoSection(
                name = "Chain Of Thought Picture",
                title = "Chain of thought with a picture",
            ) { ChainOfThoughtPictureDemo() },
        ),
    ),
    GalleryDemo(
        name = "Tools",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Tool", title = "Tool call") { ToolDemo() },
            DemoSection(name = "Tool States", title = "States") { ToolStatesDemo() },
            DemoSection(name = "Confirmation") { ConfirmationDemo() },
            DemoSection(name = "Confirmation Tool", title = "Approving a tool call") { ConfirmationToolDemo() },
        ),
    ),
    GalleryDemo(
        name = "Agents",
        category = GalleryCategory.Ai,
        sections = listOf(
            DemoSection(name = "Subagent") { SubagentDemo() },
            DemoSection(name = "Subagent Parallel", title = "Subagents side by side") { SubagentParallelDemo() },
            DemoSection(name = "Agent") { AgentDemo() },
            DemoSection(name = "Agent Minimal", title = "Without tools") { AgentMinimalDemo() },
        ),
    ),
    GalleryDemo(
        name = "Transfer",
        category = GalleryCategory.Utilities,
        sections = listOf(
            DemoSection(name = "Clipboard") { ClipboardDemo() },
            DemoSection(name = "Drag And Drop") { DragAndDropDemo() },
        ),
    ),
    GalleryDemo(name = "Typewriter", category = GalleryCategory.Motion) { TypewriterDemo() },
    GalleryDemo(
        name = "Web Preview",
        category = GalleryCategory.Code,
        sections = listOf(
            DemoSection(name = "Web Preview") { WebPreviewDemo() },
            DemoSection(name = "Web Preview Console", title = "With a console") { WebPreviewConsoleDemo() },
            DemoSection(name = "Web Preview Blank", title = "Nothing loaded") { WebPreviewBlankDemo() },
            DemoSection(name = "Web Preview Web View", title = "With a web view") { WebPreviewWebViewDemo() },
        ),
    ),
) +
    platformDemos()

# ScribiNotes (Android)

A fast, native, local-first note-taking app for Android built with **Kotlin + Jetpack Compose**, **Google Sans** typography, and **Material 3 Expressive Design**.

> **Latest Release:** **v1 • Beta 1** — download `scribinotes_v1-b1_gh.apk` from [GitHub Releases](https://github.com/MCrganMan/scribinotes/releases/tag/v1-beta.1).

## Features (v1 • Beta 1)

### Appearance & Platform Polish
- **Material 3 Expressive Design**: Rounded expressive shapes, Google Sans typography across all text styles, and smooth transitions.
- **Dynamic & Curated Color Palettes**: Supports Android 12+ **Dynamic** wallpaper colors plus 5 built-in palettes (**Indigo**, **Slate**, **Sage**, **Coral**, **Berry**) across **System**, **Light**, and **Dark** theme modes. Persisted locally and configurable from both the Library toolbar and Notebook Settings.
- **Android 12+/13+ Themed App Icon**: Adaptive launcher icon with a crisp monochrome layer for system color-themed icons.

### Library & Workspace
- **Notebook Library**: Create, rename, favorite, search, filter by folder, and delete notebooks with styled book-spine covers.
- **Multi-Tab Workspace**: Phone 2-column tab overview grid and Tablet inline tab chips for switching quickly between open notebooks.
- **Paper Templates & Themes**: Blank, Ruled, Grid, Dotted, and Cornell templates across White, Cream, and Dark paper themes.

### Responsive Tools & Movable Dock
- **Utilities Categorization**: Dedicated **Lasso**, **Pens**, **Tools**, and **Recordings** categories — positioned below the top bar on phones and inline on tablets.
- **Movable, Scrollable Floating Dock**: 100%-rounded floating utilities bar that docks to **8 corner/edge positions** with live target indicator dots while dragging. The drag handle stays pinned while the buttons scroll horizontally (or vertically on side docks) so every action is reachable on narrow phone screens.
- **Redesigned Tool Config UI**: Rounded `DropdownMenu` popovers with pen-style icons, stroke width previews, independent per-tool colors & custom color picker, and smart ink toggles.

### Inking, Shapes, Eraser & Math Instruments
- **Pen** (`Ballpoint`, `Fountain`, `Brush` with matching dynamic icons and pressure-aware sizing), **Pencil** (two-pass graphite rendering), **Highlighter** (translucent flat-cap strokes), and **Shape** (`Auto`, `Line`, `Rectangle`, `Oval`).
- **Smart Ink**: Configurable **Hold for Shape** (`550ms` snap-to-shape) and **Scribble to Erase** per tool.
- **Eraser Modes & Live Circle**: Choose between **Stroke**, **Standard** (partial split erase), and **Precision** (fine partial erase) with an adjustable size slider and live eraser range circle on the canvas.
- **Removable Tape**: Draw opaque masking strips over notes; tap to peek/reveal or cover again.
- **Direct-Draw Math Tools**: Draggable translucent **Ruler**, **Semi-Circle (Protractor)**, **Circler (Compass)**, and **Triangle**. Write directly along instrument edges with snap-to-edge drawing, and control angle/size from the non-overlapping top-center pill.

### Selection, Rich Media & Audio
- **On-Canvas Selection Frame & Lasso**: Tap any **photo**, **sticker**, or **text annotation** (or circle items with the **Lasso** in Freehand/Square mode) to show a blue dashed selection frame with a **top-center rotation handle**, **bottom-right resize handle**, and the floating **`N selected`** action pill (Edit, Duplicate, Cut, Copy, Paste, Recolor, Resize, Delete).
- **Rich Text Annotations**: Full zoom/pan support in Text mode, draggable text boxes, **Bold**, **Italic**, font size slider (`12–36sp`), text color swatches, and optional highlight backgrounds.
- **Stickers & Photos**: Insert emoji stickers from the Tools menu or import photos from device storage — move, rotate, resize, duplicate, and lasso them right on the page.
- **Audio Recordings**: Record and play back `.m4a` voice memos tied to each notebook.

### Navigation, Gestures & Export
- **Centroid Pinch-to-Zoom & Pan**: Natural pinch-to-zoom (`0.5x`–`4x`) anchored at your fingers with a 12% deadzone to prevent accidental zooming while scrolling.
- **Single & Continuous Page Views**: Switch between Horizontal/Vertical scrolling and Single/Continuous page modes. Edge-aware page swiping works at all zoom levels (swipe left → next page or hold 2.5s on the last page to add a new page; swipe right → previous page).
- **Seamless Page Continuation**: Optional Single Page setting that smoothly transitions into Continuous view when zoomed past `100%` (phones) or `120%` (tablets), while preserving zoom across page changes.
- **Auto-Hiding HUD**: Unified bottom page navigation / zoom percentage / undo-redo HUD that automatically hides after `1s`.
- **Undo / Redo, PDF Export & Local Persistence**: Per-page undo/redo stacks, multi-page PDF export, and automatic local JSON storage (`filesDir/scribinotes/notebooks.json`).

## Build & Install
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install to a connected Android device/emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure
- `app/src/main/java/com/scribinotes/app/model/Models.kt` — Serializable data models (`Notebook`, `NotePage`, `Stroke`, `TapeStrip`, `TextAnnotation`, `PageSticker`, `PagePhoto`, `AudioRecording`, enums)
- `app/src/main/java/com/scribinotes/app/data/StrokeGeometry.kt` — Hit-testing, partial erasing, scribble detection, shape recognition, math tool edge snapping, and lasso math
- `app/src/main/java/com/scribinotes/app/data/NotebookRepository.kt` — JSON persistence and starter notebook
- `app/src/main/java/com/scribinotes/app/data/PdfExporter.kt` — Multi-page PDF export using Android `PdfDocument`
- `app/src/main/java/com/scribinotes/app/data/AudioRecorderPlayer.kt` — AAC `.m4a` audio recording & playback helper
- `app/src/main/java/com/scribinotes/app/ui/theme/Theme.kt` — Material 3 Expressive theme, Dynamic + curated color palettes, typography, shapes, and palette picker UI
- `app/src/main/java/com/scribinotes/app/ui/viewmodel/ScribiNotesViewModel.kt` — App state, persistence, theme prefs, undo/redo, tools, lasso/object selection, stickers, photos, and audio
- `app/src/main/java/com/scribinotes/app/ui/library/LibraryScreen.kt` — Expressive notebook library grid, search, folder chips, palette dialog, and create/rename dialogs
- `app/src/main/java/com/scribinotes/app/ui/editor/PaperBackground.kt` — Paper template rendering on `DrawScope`
- `app/src/main/java/com/scribinotes/app/ui/editor/MathToolOverlay.kt` — Interactive Ruler, Protractor, Compass, and Triangle overlay
- `app/src/main/java/com/scribinotes/app/ui/editor/NoteCanvas.kt` — Drawing canvas, zoom/pan/swipe gestures, math edge snapping, eraser circle, selectable object frames, and rich text dialog
- `app/src/main/java/com/scribinotes/app/ui/editor/EditorScreen.kt` — Top bar, tabs, category bar, movable scrollable floating dock, tool config popovers, recording panel, and settings dialog
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` — Android 12+ monochrome themed app icon layer

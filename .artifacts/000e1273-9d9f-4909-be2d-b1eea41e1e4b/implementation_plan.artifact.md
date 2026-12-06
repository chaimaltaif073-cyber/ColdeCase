# Final Evidence Board UI/UX Enhancement Implementation Plan

Transform the ColdCase final evidence board into a cinematic, professional detective investigation wall in landscape orientation, featuring dark corkboard texture, ivory/warm beige paper cards, red pushpins, and red connecting strings.

## User Review Required

> [!IMPORTANT]
> - **Landscape Orientation**: The Final Evidence Board activity will be locked to landscape orientation (`android:screenOrientation="landscape"`).
> - **Cinematic Corkboard Canvas**: A custom corkboard layout combining pinned photo cards, task note cards, and red yarn string connectors drawn dynamically on a canvas/overlay.

## Proposed Changes

### UI Layouts & Drawables
- [NEW] `app/src/main/res/layout/activity_final_crime_board.xml`: Cinematic landscape layout with dark corkboard background (`#1A1412`), header, and scrollable corkboard workspace containing evidence photos and investigation notes.
- [NEW] `app/src/main/res/layout/item_cork_photo.xml`: Realistic polaroid photo card with red pushpin, ivory border, shadow, and caption.
- [NEW] `app/src/main/res/layout/item_cork_note.xml`: Pinned sticky/index note card for investigation tasks with red pushpin, cream paper background, and status/priority indicators.
- [UPDATE] `app/src/main/res/drawable/board_pin.xml`: Detailed red pushpin vector/shape.
- [UPDATE] `app/src/main/res/drawable/board_red_yarn.xml`: Realistic red thread/yarn styling.

### Activities & Adapters
- [NEW] `app/src/main/java/com/coldcase/app/FinalCrimeBoardActivity.java`: Landscape activity loading dynamic `BoardPhoto` and `BoardTask` records from Room via `caseId`, displaying them in an immersive corkboard composition with red string connectors.
- [UPDATE] `app/src/main/AndroidManifest.xml`: Register `FinalCrimeBoardActivity` with landscape orientation.
- [UPDATE] `app/src/main/java/com/coldcase/app/InvestigationBoardActivity.java` & `app/src/main/res/layout/activity_investigation_board.xml`: Add button to launch `FinalCrimeBoardActivity`.

## Verification Plan

### Automated Tests
- Build test: `./gradlew :app:assembleDebug`

### Manual Verification
- Deploy to emulator / device.
- Open a case, navigate to Investigation Board, tap "VIEW FINAL CRIME BOARD (LANDSCAPE)".
- Verify landscape orientation, cinematic dark corkboard background, pinned photo and task cards, and red string connections.
- Verify data loads dynamically from Room database.

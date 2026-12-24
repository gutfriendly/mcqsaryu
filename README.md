# Learning World – Kids (Android)

A native, offline-first educational game for two separate learner profiles:
- **Harishri – UKG path:** alphabet recognition, early word practice, Hindi letters and words, counting, early addition/subtraction, equal-group exploration, and finger-drawing practice.
- **Twinkle – advanced path:** English phonics and spelling, sentence comprehension, Hindi reading, number work, addition/subtraction, multiplication groups, tables, early division, patterns, writing practice, and the retained GK question bank.

## Game features
- Separate profiles and locally saved star totals.
- Island-style subject navigation and short randomized challenges.
- Encouraging feedback and explanations after each answer.
- Android Text-to-Speech for English prompts where a voice is available on the device.
- Finger-drawing practice pad with guide characters.
- Existing GK quiz bank and wrong-answer retry flow retained.
- No internet permission, ads, external links, or video feed.

## Build APK with GitHub Actions
1. Upload the contents of this project to the root of a GitHub repository.
2. Keep `.github/workflows/android.yml` in place.
3. Push to `main` or `master`, or run **Build Android APK** manually from Actions.
4. Download the `GK-Champion-Class-1-APK` artifact from the completed workflow.

## Technical details
- Native Android Java, single Activity, programmatic UI.
- Android Gradle Plugin 8.5.2; Gradle 8.7; Java 17.
- minSdk 23; compile/target SDK 35.
- Progress stored locally with SharedPreferences.
- Main learning content works offline. Device Text-to-Speech voice availability/language depends on Android settings.

## Important learning note
This is a first integrated learning-game build, not a replacement for school teaching or pencil-and-paper practice. Writing practice is a finger-drawing pad; it does not automatically recognise handwriting or grade letter formation. Parents should continue short real-paper writing sessions with the child.


## Twinkle — GK Level 3 update
- Competition date shown in the app: 22 December 2026.
- Topics: My Body, Festivals of India, Animal Baby Names, Important Days and Dates, National Symbols, Plants, Monuments of India, Our Houses, and Shapes.
- The six newly added topics contain 10 MCQs each.
- Harishri's separate UKG GK question path is unchanged.


## Twinkle Level 3 — expanded dynamic GK bank
- 9 topics × 30 questions each = 270-question bank.
- Each topic round randomly selects 10 questions and shuffles the answer options.
- Mixed GK Adventure randomly selects 100 questions from the complete bank.
- The selected questions change on each play-through.
- Harishri's UKG question bank and its 4-question mixed round are preserved.
- Competition date: 22 December 2026.

## Twinkle Class 1 Maths Kingdom (added)
- Added all 14 Maths chapters from the supplied textbook contents: Learning Basics, Ordinal Numbers, Numbers Up to 50, Shapes, Numbers Up to 100, Numerals on Abacus, Comparison of Numbers, Ordering of Numbers, Addition of Three Numbers, Multiplication, Data Handling, Money, Time, and Measurement.
- Each chapter provides 30 practice questions (420 Maths questions total); the mixed Maths challenge selects 30 random questions.
- Every Maths question has a small **Understand** button. It opens a child-friendly, step-by-step teacher-style explanation before the child answers.
- Maths addition is only shown in Twinkle's profile. Harishri's UKG section and the existing GK question bank are unchanged.


## Twinkle — school textbook GK expansion
- Added all remaining non-duplicate GK chapters visible in the supplied Class 1 textbook contents.
- Existing Level 3 topics (Festivals, My Body, Animal Baby Names, Monuments of India, etc.) are retained and not duplicated.
- Added 36 new school-book topics, including The Sky; Mountains, Plains and Seas; Weather and Seasons; Plants Around Us; Flowers; Fruits and Vegetables; Animals Around Us; Land Animals; Animals That Live in Water; Animals with Wings; Homes of Animals; Homes, Forts, Towers and Bridges; What We Wear; Cars, Boats and Planes; Jobs; Where Are They Going?; Fun and Games; Bats and Balls; Making Music; The Five Senses; Materials; Things We Use; Computers; Stories; Rhymes; Story Creatures; Cartoons and Movies; Sounds; How Many?; Pairs; Day and Night; Odd One Out; My India; Famous Indians; Reading Signs; and Houses of Prayer.
- Each new chapter has at least 21 practice items; the original nine GK topics remain intact.
- Each topic card starts a short randomized round and shuffles answer options. Mixed GK Adventure draws 100 questions from the complete bank.
- New school-book GK content is available only in Twinkle's profile. Harishri's separate UKG section is unchanged.


## Maths Kingdom – child-friendly Understand lessons (v8)
The Understand button now gives a concrete, spoken-teacher-style explanation for every maths question:
- subtraction uses a Saryu-and-apples take-away story with visible apple groups;
- pairs are explained as two people/two shoes together;
- addition uses joining apple groups;
- multiplication uses equal groups/plates;
- other chapters use child-friendly examples for ordinal positions, shapes, tens and ones, abacus, comparison, ordering, charts, money, time and measurement.

## v9 – Better teaching interaction and Back navigation
- Understand lessons now include teacher prompts and a step-by-step child practice routine.
- Added a Listen button to read the lesson aloud using Android TextToSpeech.
- Added a visible Back to Learning Home control with confirmation during a quiz.
- Android system Back during a quiz returns to the selected learner's home instead of closing the app.
- Android Back outside a quiz returns to the profile chooser while a learner is selected.

## v10 – System Back + redesigned Understand lesson
- Android 13+ uses the platform OnBackInvokedDispatcher callback (the legacy Activity.onBackPressed override is not relied on).
- Android 12 and below use Activity.onBackPressed fallback.
- Back during a quiz asks whether to keep playing or return to the selected learner's home.
- Back from a learner home returns to the profile chooser; Back at the chooser asks before exiting.
- Maths Understand is now a custom, scrollable, colour-coded lesson popup with separate sections for the idea, example, guided practice, and child explanation prompt. Listen and Got It buttons are separated at the bottom.

## v11 – Back handling hardening and lesson structure
- Register system Back callback after Activity resumes; unregister on pause and re-register on resume.
- Prevent duplicate leave/exit dialogs.
- Android 12 and below use Activity.onBackPressed; Android 13+ use OnBackInvokedDispatcher.
- Understand popup has topic-specific Big Idea, worked example, guided practice and child explanation prompt.

## Twinkle Brain Games (v15)
- Added a Twinkle-only Brain Games & Shape Lab entry on the profile learning home.
- Maze Explorer: child drags a star through a simple grid maze using touch; walls block movement, and reaching the house completes the maze. Includes restart and in-app/hardware Back navigation.
- Shape Sorting Lab: six draggable 2D/3D shapes (circle, square, triangle, sphere, cube, cone) must be dropped onto shuffled matching name targets. Includes restart and progress feedback.
- Harishri's UKG profile and existing quiz content are not changed by these additions.


## v18 – Puzzle navigation and maze progression
- Maze Explorer now generates 20 deterministic, connected maze layouts (one per level) with Previous, Next, and Restart controls.
- Puzzle board Back controls return to the puzzle hub; puzzle hub Back returns to Twinkle Learning Home. Android system Back follows the same page hierarchy.
- Shape Builder remains one six-piece HOUSE (घर) assembly activity. Its six pieces are explicitly named ROOF 1, ROOF 2, WALL 1, WALL 2, DOOR, and WINDOW.
- Shape Builder is not represented as 20 different shape puzzles in this build.
- Build and physical-device touch testing are not certified in this environment; test the ZIP in Android Studio and on the target phone.

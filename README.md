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


## Harishri UKG – Number names 1–100
- Added a dedicated interactive Number Names lesson in Harishri's Maths section.
- Each number from 1 to 100 is shown with tappable individual digit buttons. The final button speaks every digit in order, then the complete number name.
- Examples: 11 → “one”, “one”, then “eleven”; 12 → “one”, “two”, then “twelve”; 21 → “two”, “one”, then “twenty one”; 100 → “one”, “zero”, “zero”, then “one hundred”.
- Previous/Next navigation lets the child practise in sequence. Harishri's existing UKG learning and Twinkle's GK sections are otherwise unchanged.

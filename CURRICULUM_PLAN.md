# Aao Jaanein Sikhein — National Bilingual Curriculum Plan

## Product goal

Build an offline-first Android learning app for Nursery, LKG, UKG, and Classes 1–5. The course will use a general national curriculum approach, with Hindi and English as learning languages. Every lesson must support on-screen reading and Android Text-to-Speech (TTS).

This is an original learning resource aligned to the broad learning goals and age-stage approach of India's National Curriculum Frameworks. It is not presented as an official NCERT textbook or as a substitute for a school's prescribed textbook.

## Curriculum alignment

- Foundational Stage: Nursery, LKG, UKG, and Classes 1–2 (approximately ages 3–8). Prioritise play, stories, songs, oral language, early literacy, early numeracy, exploration, art, movement, and observation.
- Preparatory Stage: Classes 3–5 (approximately ages 8–11). Build reading, writing, speaking, mathematics, arts, physical education, and interdisciplinary understanding of the natural and social world.
- Use age-appropriate formative activities. Avoid formal high-pressure tests for the youngest learners.
- Source frameworks: NCF for Foundational Stage 2022 and NCF for School Education 2023 (official NCERT/NCF portal).

## Class-wise subject map

| Level | Learning areas / subjects |
|---|---|
| Nursery | Hindi oral language, English oral language, pre-number concepts, shapes and colours, my surroundings, stories and rhymes, art and movement |
| LKG | Hindi readiness, English readiness, early mathematics, environmental awareness, stories and rhymes, art and fine-motor activities |
| UKG | Hindi literacy readiness, English literacy readiness, numbers and operations readiness, environmental studies, stories and poems, art and movement |
| Class 1 | Hindi, English, Mathematics, Environmental Studies, Art Education, Physical Education and Well-being |
| Class 2 | Hindi, English, Mathematics, Environmental Studies, Art Education, Physical Education and Well-being |
| Class 3 | Hindi, English, Mathematics, The World Around Us, Art Education, Physical Education and Well-being, introductory digital literacy |
| Class 4 | Hindi, English, Mathematics, The World Around Us, Art Education, Physical Education and Well-being, introductory digital literacy |
| Class 5 | Hindi, English, Mathematics, The World Around Us, Art Education, Physical Education and Well-being, introductory digital literacy |

General Knowledge, values, life skills, environmental responsibility, and Indian cultural context should be integrated across suitable lessons rather than treated as memorisation-only subjects.

## Lesson structure

Every lesson should be represented as structured content, not a long unformatted text block:

1. Learning objective.
2. New words / key concepts.
3. Short explanation in age-appropriate Hindi and English.
4. Large, clear visual or diagram where it genuinely helps.
5. Listen controls for the full lesson, individual sentences, words, and examples.
6. Guided practice or an activity.
7. Short formative check with feedback.
8. Completion and progress state.

## Speech requirements

- Every lesson, instruction, example, question, and answer that contains teachable text must have a listen action.
- Hindi content uses the Hindi TTS locale; English content uses the English TTS locale.
- Mixed-language lessons must expose separate Hindi and English speech strings instead of relying on automatic language detection.
- Keep the existing Android native TextToSpeech implementation and the approved 500 ms teaching pause for split letter/word pronunciation.
- Include play, pause/stop, replay, and per-item speech controls where appropriate.
- Speech must never be the only way to access content; all learning text remains visible.

## Content quality and accessibility

- Use original explanations, examples, exercises, and stories. Do not copy entire copyrighted textbook chapters.
- Review spelling, grammar, mathematics, factual accuracy, age suitability, and translation quality before publishing a lesson.
- Prefer high-resolution, clear, relevant photographs or original illustrations; do not enlarge low-resolution sprite crops.
- Use readable typography, strong contrast, large touch targets, and uncluttered screens.
- Bundle core content and essential visuals for offline access.
- Preserve existing lessons and working features while migrating them into the class-wise structure.

## Implementation sequence

1. **Curriculum foundation:** establish class, subject, unit, lesson, language, media, activity, and assessment data models.
2. **Class-wise navigation:** add Nursery through Class 5 selection, followed by subject and unit navigation.
3. **Lesson player:** standardise read/listen controls, bilingual speech strings, visuals, and progress tracking.
4. **Foundational content:** build Nursery, LKG, UKG, and Classes 1–2 with play-based activities.
5. **Preparatory content:** build Classes 3–5 with chapter lessons, examples, activities, and practice.
6. **Quality assurance:** verify every lesson's text, translation, TTS, offline assets, navigation, and progress on an Android device.

A class or subject should not be marked complete merely because its navigation card exists. Completion means its planned lessons have been authored, reviewed, wired to TTS, and tested.

## Current repository status

- Curriculum scope and implementation sequence are documented.
- Bilingual grade and subject data structures have been added in `Curriculum.kt`.
- The existing lesson screens remain in place; class-wise navigation and authored lesson content are the next implementation milestones.

# Accessibility and inclusion principles

Why and for whom we build: the basic ideas behind every rule in this folder.

Source: https://base.uber.com/6d2425e9f/p/47a65e, https://base.uber.com/6d2425e9f/p/434f39,
https://base.uber.com/6d2425e9f/p/90f91f, https://base.uber.com/6d2425e9f/p/4462ce

Next: [Design process](design-process.md), [Screen readers](screen-readers.md), [TalkBack](talkback.md), [VoiceOver](voiceover.md),
[Alternative text](alternative-text.md), [Text resizing](text-resizing.md),
[Inclusive language](../content/inclusive-language.md)

"A11y" is short for accessibility: 11 letters stand between the a and the y.

## What disability is

- Disability is a mismatch between what a person's body or mind can do and what the surroundings ask for. The World Health
  Organization defines it this way since 2001. It is not only a health condition of one person.
- So the app is the part to change. Each assumption in a screen ("people hear the alert", "people can drag") is a place where a
  mismatch can happen.
- Types: moving, seeing, hearing, thinking, speaking. Each can be mild, moderate or substantial.
- Each can be permanent, temporary, or come from the situation. Everyone is somewhere in this table at some time:

| | Permanent | Temporary | Situational |
|---|---|---|---|
| Moving | One arm | Broken arm | Holds a baby |
| Seeing | Blind | Dilated eyes after an exam | Drives at night |
| Hearing | Deaf | Ear infection | Loud bar |
| Thinking | Dementia | Pain medicine after surgery | Many distractions |
| Speaking | Does not speak | Lost voice | Strong accent |

Use the table instead of one "average user". Solve the hard cases first: what helps at the edges helps in the middle too. Captions,
text messages, audiobooks and touchscreens began as help for people with disabilities. Fewer steps are not always better: a step
that removes a problem for some people (type the address instead of saying it) can be better for all.

## Principles

1. **Know how your own identity shapes your view.** Your background, abilities and chances decide what you notice and what you
   miss. Look for your blind spots before you design. Not everyone had the same access to money, devices, education or time.
2. **Consider many perspectives.** Design with people, not for them. People who live with a situation take part in the design
   from the start.
3. **Impact counts more than intention.** Ask who gains and who loses with each trade-off. If it harms a group, change it. Look
   for side effects before launch, also by trying to misuse the feature. Measure after launch, and ask the people concerned what
   should change.

## Rules

- MUST NOT need one single ability for a task. Offer a second way for every gesture, sound, color and time limit.

| If the screen needs | Also offer |
|---|---|
| Hearing an alert | Text and vibration |
| Seeing a color or a map | Words, see [Alternative text](alternative-text.md) |
| A swipe, drag or long press | A button, and a custom action, see [Screen readers](screen-readers.md#custom-actions) |
| Reacting fast | No limit, or at least 10 times as long, see [Design process](design-process.md#time) |
| Speaking | Typing |
| Remembering something from an earlier screen | The information on this screen. The library's own rule |

- MUST build accessibility into the first version. Base tells of a safety feature, Pin Code, that launched without screen reader
  support. A safety or payment feature that a screen reader cannot use is a defect, not a missing extra (the library's own rule).
- MUST ask before each trade-off: who cannot use this now?
- SHOULD test with people who use assistive technology every day.

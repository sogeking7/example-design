## Skills

For all Kotlin and Compose work in `kmp/`, read `~/.claude/skills/compose-kotlin-agent-skills/SKILL.md` first, then the
sub-skill and the file in its `references/` that fit the task:

- Compose UI, motion, recomposition and screen audits: `android-kotlin-compose`
- Structure, state and data flow: `android-kotlin-architecture`
- Tests: `android-kotlin-testing`

This repository's own rules win where they differ: `docs/AGENTS.md` and its guides. `base-ui` is a design-system library,
not an app: it has no ViewModels, Hilt, Room, network or string resources, and its components take their state and
callbacks from outside. Motion follows Telegram (`docs/foundations/motion.md`), looks follow Base, and the text uses
the bundled Roboto on Android and the system font on iOS.

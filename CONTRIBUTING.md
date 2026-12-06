# Contributing to Lain

Thanks for wanting to help! Lain is a small project in early development, so every bug report and idea counts.

## Try it first

The fastest way to help is to run the app: grab the latest APK from
[Releases](https://github.com/xvoidsx/lain-app/releases), use it on your phone, and report what breaks or feels wrong as an issue. Bugs, rough edges and ideas are all welcome.

## Code

- Read `AGENTS.md` first — it is the project's working guide.
- One task per pull request, one commit per task.
- Before you open a PR, run the checks:
  ```bash
  ./gradlew ktlintFormat
  ./gradlew --continue assembleDebug testDebugUnitTest ktlintCheck detekt
  python3 tools/check_strings.py
  ```
- All user-visible strings go in `strings.xml`, in English. No hard-coded text in Kotlin.

## Privacy rules

Lain is private by design, and contributions must keep it that way:

- No telemetry, no analytics SDKs, no Google Play Services, no Firebase.
- Nothing leaves the phone except model downloads and explicit tool calls (search, news, weather, Wikipedia, maps) — and every one of those goes through `NetworkGate`.
- Actions that do something (alarm, timer, calendar) ask first.
- Only add dependencies with GPL-3.0-compatible licences, and list each one in `docs/specs/LICENSES.md`.
- Leave `third_party/llama.cpp` alone — it is a pinned submodule, never edited in-tree.

AI tools are fine for writing code, with the same responsibility as writing it yourself: you own what you submit, and say so in the PR if an AI wrote a substantial part of it.

## Be kind

We are a small crew. Be kind, assume good intent, and keep it plain.

## License

Contributions are under the same license as the project: GPL-3.0.

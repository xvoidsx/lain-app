<div align="center">

# Lain

**A private, local-first AI chat for Android.**

The model runs on your phone — no account, no cloud, no API key.

</div>

## What it is

Lain is a chat app with a small language model that lives on your device. Ask it things, and it answers from what it knows — or looks things up for you when it needs to.

- **Chat** — streaming answers, markdown, code, tables, edit and regenerate, chat list and search, export and share
- **Local models** — LFM3-1.7B is the default brain, switchable in the app; an optional bigger brain for phones with 8 GB+ RAM
- **Tools** — web search, English news with a daily briefing, weather, Wikipedia, calculator and unit conversions, alarm, timer, calendar and maps
- **Memory** — things about you, topics and facts, all visible, editable and deletable
- **Voice** — dictation and spoken answers
- **Documents** — read PDFs and text files, ask questions about them
- **Private by design** — offline mode, a log of everywhere your data went, app lock, private chats

## Install

1. Download the latest APK from [Releases](https://github.com/xvoidsx/lain-app/releases).
2. Install it on your phone (allow installing from unknown sources when asked).
3. Open Lain and download a model — LFM3-1.7B is the default and fits most phones.

Needs Android 9 or newer, arm64. The model downloads are a few hundred MB to a few GB, so use Wi-Fi.

## Build from source

```bash
git clone https://github.com/xvoidsx/lain-app.git
cd lain-app
git submodule update --init --recursive
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Roadmap

This is an early test build — the first xvoidsx cut of the app. Next up: polish from real use on a phone, then we decide what ships in a first proper release.

## License

GPL-3.0 — see [LICENSE](LICENSE).

## Credits

Lain is a fork of [Hain](https://github.com/oskar26/hain) by Oskar, rebranded and maintained by [xvoidsx](https://xvoidsx.org).

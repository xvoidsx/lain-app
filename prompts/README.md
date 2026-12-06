# prompts/

| File | Use |
|---|---|
| `system_full.en.txt` | Default system prompt for LFM3-1.7B (≈430 tokens filled). |
| `system_short.en.txt` | Battery saver / low-RAM devices (≈180 tokens). |
| `extract_facts.txt` | Background extraction (T-114): lasting facts about the user from the last ≤ 12 messages, JSON forced by a grammar. Copy in `core-memory/src/main/assets/prompts/` (a test checks they match). |
| `compare_facts.txt` | Background extraction (T-114): is a new fact the same as, an update of, a contradiction of or new next to the closest saved one. Copy in `core-memory/src/main/assets/prompts/`. |
| `lfm3-1.7b_chat_template.jinja` | Official template, reference only. `PromptBuilder` re-implements it in Kotlin. Golden tests must match its output. |
| `lfm3-omni-2b_chat_template.jinja` | Omni template, reference only. |
| `lfm3-1.7b_tokenizer_config.json` | Special tokens reference. |

Placeholders: `{weekday} {date} {time} {timezone} {city} {emergency_number} {memory_snippets} {user_custom_instructions} {language_rule}`.
Unfilled placeholders must be removed (empty string), never sent literally.

Omni voice mode: system prompt must be exactly `Respond with interleaved text and audio.`; put the short prompt at the top of the first user message instead.
These files are copied into `core-llm/src/main/assets/prompts/` by hand (see T-031, guarded by
`PromptAssetsTest`: the assets must match this folder exactly). Edit them here only. Lain is
English-only: there are no German prompt files, and the app never loads one.

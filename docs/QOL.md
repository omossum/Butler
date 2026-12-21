# QOL building blocks

These pieces are self-contained and are not wired into the screens yet.

| Piece | File | Wire it in |
| --- | --- | --- |
| Message bookmarks | `core/data/MessageBookmarks.kt` | Inject into `ChatViewModel`; add a star action to the message long-press menu that calls `toggle(chatId, messageId, text)`; list `all` on a new screen. |
| Chat drafts | `core/data/ChatDrafts.kt` | In `ChatViewModel`, restore `get(chatId)` into the composer on open, call `set` as the text changes (debounced), and `clear` after a send. |
| Settings backup | `core/data/SettingsBackup.kt` | Add Export and Import rows in Settings, using the system file picker, calling `export()` and `import(text)`. |
| Reply stats | `core/generation/ReplyStats.kt` | Record the start time, first-token time and end time of a stream, then show `summary(...)` under the reply. |
| Chat search | `feature/chat/ChatSearch.kt` | A search field in the chat top bar; `matches` over the message texts, `step` for next and previous, then scroll the list to the result. |
| Jump to bottom | `feature/chat/ChatSearch.kt` | Show `JumpToBottomButton` over the message list when it is not at the newest message; scroll to the newest on click. |

The settings backup includes `butler_prefs`, which may contain proxy details. Keep exported files private.

# Bubble skins

`core/design/BubbleSkins.kt` adds six bubble types next to the existing Story, Bubbles and Janitor layouts: Rounded, Tailed, Outlined, Soft, Notched and Glass. `Classic` is the default and leaves today's bubbles exactly as they are. `core/data/BubbleSkinPrefs.kt` remembers the pick in its own preferences file.

The skins are not wired into the screens yet:

1. **Provide the pick.** Where `MainActivity` provides the other looks, read `BubbleSkinPrefs.skin` and wrap the content in `CompositionLocalProvider(LocalBubbleSkin provides skin)`.
2. **Use it.** In `feature/chat/ChatScreen.kt`, where the Bubbles layout sets a bubble's background (search for `val bubbles =`), add `.bubbleSkin(LocalBubbleSkin.current, mine, fill, edge)` using the fill and edge colours already used there. For `Classic` it changes nothing.
3. **Offer it.** In Settings, add a row that lists `BubbleSkin.entries` and calls `BubbleSkinPrefs.set(skin)`, like the Thinking line page does for its looks.

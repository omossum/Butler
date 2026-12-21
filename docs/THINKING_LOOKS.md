# Grey heart dither: registering the new look

`feature/chat/HeartDither.kt` holds the animation (`HeartDither`) and the finished-thought box (`HeartThoughtBox`).
To list them in Settings, add the entries below. Nothing existing is replaced; the Settings preview list builds itself from the enum entries, and saved looks are stored by key, so existing choices keep working.

## 1. `core/design/ThinkingLooks.kt`

Add to `ThinkingLook` after `Field`:

```kotlin
    HeartDither("heart_dither", "Grey heart dither", "Soft grey hearts drift along the line and thicken as the thought grows"),
```

Add to `ThoughtLook` after `Button`:

```kotlin
    HeartDither("heart_dither", "Grey heart dither", "The grey hearts held still in a small square, an arrow beside it"),
```

## 2. `feature/chat/TurnViews.kt`

Every `when` over these enums must stay exhaustive, so add one branch to each.

In `ThinkingField`, after the `ThinkingLook.Field` branch:

```kotlin
        ThinkingLook.HeartDither -> HeartDither(length, modifier, still = still)
```

In `ThinkingLine`, in the `when (LocalThoughtLook.current)` block, after the `ThoughtLook.Box` branch:

```kotlin
            ThoughtLook.HeartDither -> { HeartThoughtBox(onOpen, modifier); return }
```

No other file needs a change.

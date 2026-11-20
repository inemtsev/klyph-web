---
title: "Scenes"
weight: 6
time: "4 min"
summary: "A scene is one screen of your game, with its own systems. Scenes sit on a stack, and only the top one runs."
image: "img/ideas/scenes.png"
imageAlt: "Three floating islands stacked on top of each other"
---

## Screens on a stack

Most games have several screens: title, play, pause, game over. In klyph each is a **scene**. A scene is a bundle of {{< idea "systems" >}} plus two optional actions: `onEnter` and `onExit`.

```kotlin
val pause = buildScene("pause") {
    onEnter { app -> app.audio.music.volume = 0.3f }
    onExit { app -> app.audio.music.volume = 1f }
    addSystem(Phase.INPUT) { app ->
        if (app.input.keyboard.isJustPressed(Scancode.P)) app.scenes.pop()
    }
    addSystem(Phase.RENDER) { app -> drawCentered(app, "PAUSED", y = 240f, scale = 6f) }
}
```

Scenes sit on a **stack**. Only the **top** scene's systems run:

{{< scenestack "gameOver" "play" >}}

## Three moves

| Move | What happens | Example |
|---|---|---|
| `app.scenes.replace(s)` | Every scene leaves, then `s` is the only one. | Title → Play |
| `app.scenes.push(s)` | `s` goes on top. The one below **freezes**. | Play → Pause |
| `app.scenes.pop()` | The top scene leaves. The one below carries on. | Pause → Play |

The changes happen at the **end of the frame**, so the rest of the frame finishes normally.

## Frozen, not gone

When you push `pause` on top of `play`, the play scene **freezes**. Its systems stop, and its {{< term "particles" >}}, {{< term "spritesheet" "animations" >}}, {{< term "collider" "colliders" >}}, lifetimes, fades and clock stand still. But its entities are **still drawn**, so you see the game behind the pause text. Pop the pause, and it carries on exactly where it was.

## Every scene has a clock

`scene.elapsed` is how long a scene has been on top. It starts at zero each time the scene enters the stack, and it **stops** while a pause sits on top of it. `scene.elapsedSeconds` is the same time as a `Float`, handy for maths.

A scene's systems only run while it's on top, so `app.scenes.current` is always their own scene:

```kotlin
val play = buildScene("play") {
    addSystem(Phase.UPDATE) { app ->
        // One minute of play, not counting the pauses.
        if (app.scenes.current.elapsed >= 60.seconds) app.scenes.replace(gameOver)
    }
    addSystem(Phase.RENDER) { app ->
        // On for half a second, off for half a second.
        if (app.scenes.current.elapsedSeconds % 1f < 0.5f) drawCentered(app, "GO!", y = 100f, scale = 4f)
    }
}
```

`app.time.elapsed` is different: it keeps running under a pause. A timer built on it would run out while the player is still reading "PAUSED".

{{< nerd "Imports and versions" >}}
`elapsedSeconds` is `import klyph.scene.elapsedSeconds`, and `60.seconds` is `import kotlin.time.Duration.Companion.seconds`. The scene clock is new in klyph 1.2, and `app.scenes.current` in 1.3. An `addSystem` of `runApp` itself can find the stack empty, so it reads `app.scenes.currentOrNull` instead.
{{< /nerd >}}

## Scenes clean up after themselves

Every entity spawned while a scene's `onEnter` or systems run **belongs to that scene**. When the scene leaves the stack, its entities are destroyed. That's why a new round of Gem Miner never has old gems lying around.

Entities spawned in `runApp`'s own systems belong to no scene and live forever.

{{< kip oops "Scenes have no STARTUP" >}}
A scene's systems can use any phase **except** `STARTUP` and `SHUTDOWN`. Use `onEnter` and `onExit` instead.
{{< /kip >}}

{{< nerd "Can a scene be on the stack twice?" >}}
No. `push` throws an error if that scene is already on the stack. `replace` is fine, though: replacing `play` with `play` makes it leave and enter again, which is a handy restart.
{{< /nerd >}}

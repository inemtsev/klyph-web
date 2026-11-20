---
title: "Layers (draw order)"
linkTitle: "Layers"
term: "layers"
summary: "A number that decides what's drawn on top: higher layers cover lower ones, like stacked sheets of glass."
image: "img/words/layers.png"
---

## Picture it

Painted sheets of glass, stacked. The cave wall on the bottom sheet, the cart and gems on the next, sparkles on top. You see through to the lower sheets wherever the upper ones are empty.

## In klyph

`Sprite`, `Text`, `ParticleEmitter` and every `app.canvas` drawing take a `layer`:

```kotlin
const val LAYER_WALL = -10    // at the back
const val LAYER_THINGS = 1    // cart, gems, rocks
const val LAYER_SPARKLES = 2  // in front
```

Higher numbers are drawn on top. Any `Int` works, negatives too.

## Three spaces

Drawings on `app.canvas` (in `RENDER` only) also take a **space**. klyph draws the three spaces in this order:

1. **`DrawSpace.BACKGROUND`**: under the whole world, measured in window points. The camera doesn't move it. Perfect for a sky.
2. **`DrawSpace.WORLD`**: in the world with your sprites, so it moves and zooms with the {{< term "camera" >}}.
3. **`DrawSpace.SCREEN`**, the default: on top of everything, in window points. For the {{< term "hud" "HUD" >}}.

Layers sort drawings **inside** a space. A background drawing stays under the world, whatever its layer.

A whole sky in one line:

```kotlin
app.canvas.drawRect(x = 0f, y = 0f, width = 800f, height = 600f, color = Color.CYAN, space = DrawSpace.BACKGROUND)
```

(`DrawSpace` is `import klyph.render.DrawSpace`.) Want a sky that scrolls a little as the camera moves? Use {{< term "parallax" >}} instead.

{{< kip tip "Use a few layers, not one each" >}}
Group things into a handful of layers: background, world, effects, HUD. If two different pictures overlap **in the same layer**, which one wins isn't promised, so give them different layers.
{{< /kip >}}

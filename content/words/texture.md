---
title: "Texture"
summary: "A picture loaded into the graphics card, ready to draw. Sprites show part or all of a texture."
image: "img/words/texture.png"
---

## Picture it

A `.png` file sits on your disk. To draw it fast, the computer copies it into the graphics card's own memory. That copy is a **texture**. A {{< term "sprite" >}} then says "draw this texture here, this big".

## In klyph

```kotlin
val texture = app.assets.texture("cart.png")
val region = texture.asRegion() // the whole picture
```

A `TextureRegion` is a rectangle inside a texture: the whole thing, or one frame of a {{< term "spritesheet" "sprite sheet" >}}. Sprites and particles always draw a region.

Showing a picture whole? `app.assets.region("cart.png")` does both lines in one go. Keep `texture` for a picture you cut into pieces or repeat, because `region` shares its texture with other pictures.

Load textures **once**, at startup. Loading reads the disk and talks to the graphics card, which is too slow to do every frame.

{{< nerd "Why can't I cut pieces from a region?" >}}
`region` packs your picture into one big texture together with other pictures, called an **atlas**. Sprites of different pictures can then be drawn together, which is faster. So `app.assets.region("cart.png").texture` is that shared texture, not your picture. `texture("cart.png")` loads the picture as a texture of its own, and that's the one to cut or repeat.
{{< /nerd >}}

## Repeat, don't stretch

Say you want a brick floor under a long platform. Your brick picture is 32 points wide, and the floor is 900. Stretch the picture that far and each brick turns into a long, smeared smudge.

You want the bricks **repeated** instead, like tiles on a bathroom floor:

```kotlin
val bricks = app.assets.texture("bricks.png", address = SamplerAddress.REPEAT)
app.commands.spawn {
    add(Transform, Transform(x = 450f, y = 584f))
    add(Sprite, Sprite(bricks.asRegion(), width = 900f, height = 32f, tileWidth = 32f, tileHeight = 32f))
}
```

- **`SamplerAddress.REPEAT`** tells the graphics card the picture may repeat. You choose it when the texture loads. (`import klyph.platform.SamplerAddress`)
- `tileWidth` and `tileHeight` are the size of one brick in world units. A 900-wide floor gets about 28 bricks.
- `Sprite.tiled(bricks.asRegion(), width = 900f, height = 32f)` does the same, with every brick at the picture's own size.

{{< kip oops "The whole texture, please" >}}
Only a region that covers the **whole** texture can repeat, the way `asRegion()` makes it. A piece cut from a {{< term "spritesheet" "sprite sheet" >}} can't, and neither can a texture loaded without `REPEAT`. klyph stops with an error that names the entity.
{{< /kip >}}

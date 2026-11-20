package gemminer

import klyph.app.App
import klyph.app.Assets
import klyph.render.TextureRegion

/** Every picture the game draws, loaded once at startup from the assets/ folder. */
class Art(
    val cart: TextureRegion,
    val gem: TextureRegion,
    val rock: TextureRegion,
    val sparkle: TextureRegion,
    val wall: TextureRegion,
) {
    companion object {
        fun load(assets: Assets): Art = Art(
            cart = assets.region("cart.png"),
            gem = assets.region("gem.png"),
            rock = assets.region("rock.png"),
            sparkle = assets.region("sparkle.png"),
            wall = assets.region("wall.png"),
        )
    }
}

/** A shortcut, so a system can write `app.art` instead of `app.resources.get<Art>()`. */
val App.art: Art get() = resources.get()

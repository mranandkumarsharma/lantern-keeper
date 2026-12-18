package com.jade;

import com.dataStructure.AssetPool;

/** Everything the scenes use, loaded once at startup. */
public final class Assets {
    private Assets() {
    }

    public static void load() {
        // Game Assets
        AssetPool.addSpritesheet("assets/spritesheets/decorationsAndBlocks.png", 16, 16, 0, 7, 81);
        AssetPool.addSpritesheet("assets/spritesheets/items.png", 16, 16, 0, 7, 34);
        AssetPool.addSpritesheet("assets/spritesheets/character_and_enemies_32.png", 16, 16, 0, 14, 26);
        AssetPool.addSpritesheet("assets/spritesheets/character_and_enemies_64.png", 16, 32, 0, 21, 21 * 2);
        AssetPool.addSpritesheet("assets/spritesheets/icons.png", 32, 32, 0, 7, 16);
        AssetPool.addSpritesheet("assets/spritesheets/tunnels.png", 32, 32, 0, 4, 6);
        AssetPool.addSpritesheet("assets/spritesheets/beetle.png", 16, 24, 0, 4, 4);

        AssetPool.addSpritesheet("assets/spritesheets/beacon.png", 16, 32, 0, 2, 2);

        // Engine Assets
        AssetPool.addSpritesheet("assets/spritesheets/defaultAssets.png", 24, 21, 0, 2, 2);

        // Sounds
        AssetPool.addSound("assets/sounds/theme.wav", true);
        AssetPool.addSound("assets/sounds/exit_post.wav", false);
        AssetPool.addSound("assets/sounds/break_block.wav", false);
        AssetPool.addSound("assets/sounds/bump.wav", false);
        AssetPool.addSound("assets/sounds/ember.wav", false);
        AssetPool.addSound("assets/sounds/gameover.wav", false);
        AssetPool.addSound("assets/sounds/jump-small.wav", false);
        AssetPool.addSound("assets/sounds/hero_die.wav", false);
        AssetPool.addSound("assets/sounds/tunnel.wav", false);
        AssetPool.addSound("assets/sounds/powerup.wav", false);
        AssetPool.addSound("assets/sounds/powerup_appears.wav", false);
        AssetPool.addSound("assets/sounds/stage_clear.wav", false);
        AssetPool.addSound("assets/sounds/stomp.wav", false);
        AssetPool.addSound("assets/sounds/kick.wav", false);
        AssetPool.addSound("assets/sounds/invincible.wav", false);
    }
}

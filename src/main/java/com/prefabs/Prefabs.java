package com.prefabs;

import com.component.*;
import com.component.bricks.BreakableBrick;
import com.component.bricks.RuneBlock;
import com.dataStructure.AssetPool;
import com.dataStructure.Transform;
import com.jade.GameObject;
import com.physics.BoxBounds;
import com.ui.JWindow;
import com.util.Constants;
import org.joml.Vector2f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Prefabs {
    private static JWindow runeBlockWindow = null;

    public static void setRuneBlockWindow(JWindow window) {
        runeBlockWindow = window;
    }

    public static GameObject HERO_PREFAB() {
        GameObject player = new GameObject("Hero_Prefab", new Transform(new Vector2f()), 0);

        Spritesheet characterSprites = AssetPool.getSpritesheet("assets/spritesheets/character_and_enemies_32.png");
        Spritesheet bigSprites = AssetPool.getSpritesheet("assets/spritesheets/character_and_enemies_64.png");

        AnimationMachine playerMachine = new AnimationMachine();
        // Small hero animations
        Animation idle = new Animation("Idle", 0.1f, characterSprites.sprites.subList(0, 1), false);
        Animation run = new Animation("Run", 0.1f, characterSprites.sprites.subList(0, 4), true);
        Animation jump = new Animation("Jump", 0.1f, characterSprites.sprites.subList(4, 6), false);
        Animation swim = new Animation("Swim", 0.1f, characterSprites.sprites.subList(9, 14), true);
        playerMachine.setStartAnimation("Idle");

        // Big hero animations
        Animation bigIdle = new Animation("BigIdle", 0.1f, bigSprites.sprites.subList(0, 1), false);
        Animation bigRun = new Animation("BigRun", 0.1f, bigSprites.sprites.subList(0, 4), true);
        Animation bigJump = new Animation("BigJump", 0.1f, bigSprites.sprites.subList(4, 6), false);
        Animation bigSwim = new Animation("BigSwim", 0.1f, bigSprites.sprites.subList(9, 14), true);

        // Fire hero animations
        Animation fireIdle = new Animation("FireIdle", 0.1f, bigSprites.sprites.subList(21, 22), false);
        Animation fireRun = new Animation("FireRun", 0.1f, bigSprites.sprites.subList(21, 25), true);
        Animation fireJump = new Animation("FireJump", 0.1f, bigSprites.sprites.subList(25, 27), false);
        Animation fireSwim = new Animation("FireSwim", 0.1f, bigSprites.sprites.subList(30, 35), true);

        Animation death = new Animation("Death", 0.1f, characterSprites.sprites.subList(6, 7), false);

        // Set up animation state transfers
        // IDLE
        idle.addStateTransfer("StartRunning", "Run");
        idle.addStateTransfer("StartJumping", "Jump");
        idle.addStateTransfer("StartSwim", "Swim");
        idle.addStateTransfer("StartBig", "BigIdle");
        idle.addStateTransfer("Die", "Death");

        bigIdle.addStateTransfer("StartRunning", "BigRun");
        bigIdle.addStateTransfer("StartJumping", "BigJump");
        bigIdle.addStateTransfer("StartSwim", "BigSwim");
        bigIdle.addStateTransfer("StartSmall", "Idle");
        bigIdle.addStateTransfer("StartFire", "FireIdle");

        fireIdle.addStateTransfer("StartRunning", "FireRun");
        fireIdle.addStateTransfer("StartJumping", "FireJump");
        fireIdle.addStateTransfer("StartSwim", "FireSwim");
        fireIdle.addStateTransfer("StartBig", "BigIdle");

        // RUN
        run.addStateTransfer("StartJumping", "Jump");
        run.addStateTransfer("StartIdle", "Idle");
        run.addStateTransfer("StartSwim", "Swim");
        run.addStateTransfer("StartBig", "BigRun");
        run.addStateTransfer("Die", "Death");

        bigRun.addStateTransfer("StartJumping", "BigJump");
        bigRun.addStateTransfer("StartIdle", "BigIdle");
        bigRun.addStateTransfer("StartSwim", "BigSwim");
        bigRun.addStateTransfer("StartSmall", "Run");
        bigRun.addStateTransfer("StartFire", "FireRun");

        fireRun.addStateTransfer("StartJumping", "FireJump");
        fireRun.addStateTransfer("StartIdle", "FireIdle");
        fireRun.addStateTransfer("StartSwim", "FireSwim");
        fireRun.addStateTransfer("StartBig", "BigRun");

        // JUMP
        jump.addStateTransfer("StartRunning", "Run");
        jump.addStateTransfer("StartIdle", "Idle");
        jump.addStateTransfer("StartSwim", "Swim");
        jump.addStateTransfer("StartBig", "BigJump");
        jump.addStateTransfer("Die", "Death");

        bigJump.addStateTransfer("StartRunning", "BigRun");
        bigJump.addStateTransfer("StartIdle", "BigIdle");
        bigJump.addStateTransfer("StartSwim", "BigSwim");
        bigJump.addStateTransfer("StartSmall", "Jump");
        bigJump.addStateTransfer("StartFire", "FireJump");

        fireJump.addStateTransfer("StartRunning", "FireRun");
        fireJump.addStateTransfer("StartIdle", "FireIdle");
        fireJump.addStateTransfer("StartSwim", "FireSwim");
        fireJump.addStateTransfer("StartBig", "BigJump");

        // SWIM
        swim.addStateTransfer("StartRunning", "Run");
        swim.addStateTransfer("StartJumping", "Jump");
        swim.addStateTransfer("StartIdle", "Idle");
        swim.addStateTransfer("StartBig", "BigSwim");
        swim.addStateTransfer("Die", "Death");

        bigSwim.addStateTransfer("StartRunning", "BigRun");
        bigSwim.addStateTransfer("StartJumping", "BigJump");
        bigSwim.addStateTransfer("StartIdle", "BigIdle");
        bigSwim.addStateTransfer("StartSmall", "Swim");
        bigSwim.addStateTransfer("StartFire", "FireSwim");

        fireSwim.addStateTransfer("StartRunning", "FireRun");
        fireSwim.addStateTransfer("StartJumping", "FireJump");
        fireSwim.addStateTransfer("StartIdle", "FireIdle");
        fireSwim.addStateTransfer("StartBig", "BigSwim");

        // Add animations to the machine
        playerMachine.addAnimation(idle);
        playerMachine.addAnimation(run);
        playerMachine.addAnimation(jump);
        playerMachine.addAnimation(swim);
        playerMachine.addAnimation(death);

        playerMachine.addAnimation(bigIdle);
        playerMachine.addAnimation(bigRun);
        playerMachine.addAnimation(bigJump);
        playerMachine.addAnimation(bigSwim);

        playerMachine.addAnimation(fireIdle);
        playerMachine.addAnimation(fireRun);
        playerMachine.addAnimation(fireJump);
        playerMachine.addAnimation(fireSwim);

        // Add the components to the GameObject
        player.addComponent(playerMachine);
        player.addComponent(new SpriteRenderer(playerMachine.getPreviewSprite()));

        BoxBounds playerBoxBounds = new BoxBounds(30, 31, false, false);
        playerBoxBounds.setXBuffer(1);
        player.addComponent(playerBoxBounds);

        player.addComponent(new Rigidbody());
        player.addComponent(new PlayerController());

        player.transform.scale.x = 32;
        player.transform.scale.y = 32;

        return player;
    }

    public static GameObject MITE_PREFAB(int type) {
        GameObject mite = new GameObject("Mite_Prefab", new Transform(new Vector2f()), 0);

        Spritesheet characterSprites = AssetPool.getSpritesheet("assets/spritesheets/character_and_enemies_32.png");

        AnimationMachine miteMachine = new AnimationMachine();
        Animation walk = null;
        Animation squash = null;
        miteMachine.setStartAnimation("Walk");

        switch (type) {
            case 1:
                walk = new Animation("Walk", 0.2f, characterSprites.sprites.subList(17, 19), true);
                squash = new Animation("Squash", 0.2f, characterSprites.sprites.subList(19, 20), false);
                break;
            case 2:
                walk = new Animation("Walk", 0.2f, characterSprites.sprites.subList(20, 22), true);
                squash = new Animation("Squash", 0.2f, characterSprites.sprites.subList(22, 23), false);
                break;
            case 3:
                walk = new Animation("Walk", 0.2f, characterSprites.sprites.subList(23, 25), true);
                squash = new Animation("Squash", 0.2f, characterSprites.sprites.subList(25, 26), false);
                break;
            case 0:
            default:
                walk = new Animation("Walk", 0.2f, characterSprites.sprites.subList(14, 16), true);
                squash = new Animation("Squash", 0.2f, characterSprites.sprites.subList(16, 17), false);
                break;
        }

        // WALK
        walk.addStateTransfer("StartSquash", "Squash");

        // SQUASH
        squash.addStateTransfer("StartWalk", "Walk");

        miteMachine.addAnimation(walk);
        miteMachine.addAnimation(squash);

        mite.addComponent(miteMachine);

        mite.addComponent(new SpriteRenderer(miteMachine.getPreviewSprite()));
        mite.transform.scale.x = 32;
        mite.transform.scale.y = 32;

        mite.addComponent(new BoxBounds(32, 32, false, false));
        mite.addComponent(new Rigidbody());
        mite.addComponent(new MiteAI());

        return mite;
    }

    public static GameObject BEETLE() {
        GameObject beetle = new GameObject("Mite_Prefab", new Transform(new Vector2f()), 0);

        Spritesheet beetleSprites = AssetPool.getSpritesheet("assets/spritesheets/beetle.png");

        AnimationMachine beetleMachine = new AnimationMachine();
        Animation walk = new Animation("Walk", 0.2f, beetleSprites.sprites.subList(0, 2), true);
        Animation spin = new Animation("Spin", 0.1f, beetleSprites.sprites.subList(2, 4), true);
        beetleMachine.setStartAnimation("Walk");

        // Switch to spin
        walk.addStateTransfer("StartSpin", "Spin");

        beetleMachine.addAnimation(walk);
        beetleMachine.addAnimation(spin);

        beetle.addComponent(beetleMachine);

        beetle.addComponent(new SpriteRenderer(beetleMachine.getPreviewSprite()));
        beetle.transform.scale.x = 32;
        beetle.transform.scale.y = 48;

        beetle.addComponent(new BoxBounds(32, 48, false, false));
        beetle.addComponent(new Rigidbody());
        beetle.addComponent(new BeetleAI());

        return beetle;
    }

    public static GameObject RUNE_BLOCK() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Set up animation machine
        AnimationMachine runeBlockMachine = new AnimationMachine();

        List<Float> waitTimeIdle = new ArrayList<>(Arrays.asList(0.4f, 0.2f, 0.2f));
        Animation idle = new Animation("Idle", waitTimeIdle, items.sprites.subList(0, 3), true);
        Animation blockHit = new Animation("BlockHit", 0.1f, items.sprites.subList(3, 4), false);

        idle.addStateTransfer("HitBlock", "BlockHit");

        runeBlockMachine.addAnimation(idle);
        runeBlockMachine.addAnimation(blockHit);
        runeBlockMachine.setStartAnimation("Idle");

        // Create game object and add components
        GameObject runeBlock = new GameObject("Rune_Block_Prefab", new Transform(new Vector2f()), 0);

        runeBlock.addComponent(runeBlockMachine);
        runeBlock.addComponent(new SpriteRenderer(runeBlockMachine.getPreviewSprite()));

        runeBlock.addComponent(new RuneBlock(runeBlockWindow.getTitle()));
        runeBlock.addComponent(new BoxBounds(Constants.TILE_WIDTH, Constants.TILE_HEIGHT, true, false));

        runeBlock.transform.scale.x = 32;
        runeBlock.transform.scale.y = 32;

        return runeBlock;
    }

    public static GameObject BRICK_BLOCK() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        GameObject brickBlock = new GameObject("Brick_Block_Prefab", new Transform(new Vector2f()), 0);
        brickBlock.addComponent(new BreakableBrick());
        brickBlock.addComponent(new BoxBounds(Constants.TILE_WIDTH, Constants.TILE_HEIGHT, true, false));
        brickBlock.addComponent(new SpriteRenderer(items.sprites.get(5)));

        brickBlock.transform.scale.x = 32;
        brickBlock.transform.scale.y = 32;

        return brickBlock;
    }

    public static GameObject EMBER() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Set up animation machine
        AnimationMachine machine = new AnimationMachine();

        List<Float> waitTimes = new ArrayList<>(Arrays.asList(0.4f, 0.2f, 0.2f));
        Animation idle = new Animation("Idle", waitTimes, items.sprites.subList(7, 10), true);
        Animation collect = new Animation("Collect", 0.1f, items.sprites.subList(7, 8), false);

        idle.addStateTransfer("CollectEmber", "Collect");

        machine.addAnimation(idle);
        machine.addAnimation(collect);
        machine.setStartAnimation("Idle");

        // Add components
        GameObject ember = new GameObject("Ember_Prefab", new Transform(new Vector2f()), 0);
        ember.addComponent(machine);

        ember.addComponent(new Ember());
        ember.addComponent(new BoxBounds(32, 32, false, true));
        ember.addComponent(new SpriteRenderer(machine.getPreviewSprite()));

        ember.transform.scale.x = 32;
        ember.transform.scale.y = 32;

        return ember;
    }

    public static GameObject MOSS_LOAF_ITEM() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Add components
        GameObject mossLoaf = new GameObject("MossLoaf_Item_Prefab", new Transform(new Vector2f()), 0);
        mossLoaf.addComponent(new MossLoaf());
        mossLoaf.addComponent(new BoxBounds(32, 32, false, true));
        mossLoaf.addComponent(new SpriteRenderer(items.sprites.get(10)));
        mossLoaf.addComponent(new Rigidbody());

        mossLoaf.transform.scale.x = 32;
        mossLoaf.transform.scale.y = 32;

        return mossLoaf;
    }

    public static GameObject FIRE_CRYSTAL_ITEM() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Add components
        GameObject fireCrystal = new GameObject("FireCrystal_Item_Prefab", new Transform(new Vector2f()), 0);
        fireCrystal.addComponent(new FireCrystal());
        fireCrystal.addComponent(new BoxBounds(32, 32, false, true));
        fireCrystal.addComponent(new SpriteRenderer(items.sprites.get(20)));
        fireCrystal.addComponent(new Rigidbody());

        fireCrystal.transform.scale.x = 32;
        fireCrystal.transform.scale.y = 32;

        return fireCrystal;
    }

    public static GameObject TUNNEL_ENTRANCE(int sprite) {
        Spritesheet tunnels = AssetPool.getSpritesheet("assets/spritesheets/tunnels.png");

        // Create gameobject and add components
        GameObject tunnel = new GameObject("Tunnel_Prefab", new Transform(new Vector2f()), 0);
        tunnel.addComponent(new BoxBounds(64, 64, true, false));
        tunnel.addComponent(new SpriteRenderer(tunnels.sprites.get(sprite)));
        tunnel.addComponent(new Tunnel(true, sprite));

        tunnel.transform.scale.x = 64;
        tunnel.transform.scale.y = 64;

        return tunnel;
    }

    public static GameObject TUNNEL_EXIT(int sprite) {
        Spritesheet tunnels = AssetPool.getSpritesheet("assets/spritesheets/tunnels.png");

        // Create gameObject and add components
        GameObject tunnel = new GameObject("Tunnel_Prefab", new Transform(new Vector2f()), 0);
        tunnel.addComponent(new BoxBounds(64, 64, true, false));
        tunnel.addComponent(new SpriteRenderer(tunnels.sprites.get(sprite)));
        tunnel.addComponent(new Tunnel(false, sprite));

        tunnel.transform.scale.x = 64;
        tunnel.transform.scale.y = 64;

        return tunnel;
    }

    public static GameObject BEACON() {
        Spritesheet sheet = AssetPool.getSpritesheet("assets/spritesheets/beacon.png");

        GameObject beacon = new GameObject("Beacon_Prefab", new Transform(new Vector2f()), 0);
        beacon.addComponent(new BoxBounds(32, 64, false, true));
        beacon.addComponent(new SpriteRenderer((Sprite) sheet.sprites.get(0)));
        beacon.addComponent(new Beacon());

        beacon.transform.scale.x = 32;
        beacon.transform.scale.y = 64;

        return beacon;
    }

    public static GameObject EXIT_LAMP() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Create gameObject add components
        GameObject exitLamp = new GameObject("Exit_Lamp_Prefab", new Transform(new Vector2f()), 0);
        exitLamp.addComponent(new BoxBounds(32, 32, false, true));
        exitLamp.addComponent(new SpriteRenderer(items.sprites.get(6)));
        exitLamp.addComponent(new ExitLamp());

        exitLamp.transform.scale.x = 32;
        exitLamp.transform.scale.y = 32;

        return exitLamp;
    }

    public static GameObject EXIT_POST() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Create gameObject add components
        GameObject exitLamp = new GameObject("Exit_Lamp_Prefab", new Transform(new Vector2f()), 0);
        exitLamp.addComponent(new BoxBounds(32, 32, false, true));
        exitLamp.addComponent(new SpriteRenderer(items.sprites.get(33)));
        exitLamp.addComponent(new ExitPost());

        exitLamp.transform.scale.x = 32;
        exitLamp.transform.scale.y = 32;

        return exitLamp;
    }

    public static GameObject FIREBALL() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Create gameObject add components
        GameObject fireball = new GameObject("Fireball_Prefab", new Transform(new Vector2f()), 0);
        fireball.addComponent(new BoxBounds(16, 16, false, true));
        fireball.addComponent(new SpriteRenderer(items.sprites.get(32)));
        fireball.addComponent(new Fireball());
        fireball.addComponent(new Rigidbody());

        fireball.transform.scale.x = 16;
        fireball.transform.scale.y = 16;

        return fireball;
    }

    public static GameObject SUN_SPARK() {
        Spritesheet items = AssetPool.getSpritesheet("assets/spritesheets/items.png");

        // Create gameObject and add components
        GameObject sunSpark = new GameObject("SunSpark_Prefab", new Transform(new Vector2f()), 0);
        sunSpark.addComponent(new BoxBounds(32, 32, false, true));
        sunSpark.addComponent(new SpriteRenderer(items.sprites.get(24)));
        sunSpark.addComponent(new Rigidbody());
        sunSpark.addComponent(new SunSpark());

        sunSpark.transform.scale.x = 32;
        sunSpark.transform.scale.y = 32;

        return sunSpark;
    }
}

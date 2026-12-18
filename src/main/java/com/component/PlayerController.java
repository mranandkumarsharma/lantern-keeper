package com.component;

import com.component.enums.PlayerType;
import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.*;
import com.physics.BoxBounds;
import com.physics.Collision;
import com.prefabs.Prefabs;
import com.util.Constants;

import static org.lwjgl.glfw.GLFW.*;

public class PlayerController extends Component {

    private AnimationMachine machine = null;
    private Rigidbody rb = null;
    private SpriteRenderer sprite = null;
    private boolean onGround = true;
    private BoxBounds bounds = null;
    private Camera camera;
    private boolean isDead = false;
    private float maxDeathY = 0;
    private float deathYJumpHeight = 20;
    private boolean movingUp = true;

    private float immunityTime = 1f;
    private float immunityLeft = 0.0f;
    private float flashLeft = 0.2f;
    private float flashTime = 0.2f;

    private int lives = 3;
    private boolean doWinAnimation = false;
    private boolean slidingDown = true;
    private float runTime = 5f;
    private float deadAnimTime = 2f;
    private boolean triggerRunAnim = true;
    private boolean triggerSlideAnim = true;

    private float invinciblityTime = 16f;
    private float invincibilityLeft = 0f;
    private boolean sunSparkPower = false;
    private float changeColorTime = 0.3f;
    private float changeColorTimeLeft = 0f;
    private int currentColor = 0;

    public PlayerType type = PlayerType.SMALL;
    private float fireballCooldownTime = 0.0f;
    private float fireballCooldown = 1f;


    private float jumpSpeed = 17000;
    private float runSpeed = 1800;
    private float fireballSpeed = 4200;

    public void setState(PlayerType type) {
        if (type == PlayerType.BIG) {
            AssetPool.getSound("assets/sounds/tunnel.wav").play();
            if (this.type == PlayerType.SMALL) {
                this.type = PlayerType.BIG;
                this.machine.trigger("StartBig");
                this.gameObject.transform.scale.y = 64;
                bounds.setHeight(63);
            } else if (this.type == PlayerType.BIG) {
                System.out.println("Collect 100 points!");
            }
        } else if (type == PlayerType.FIRE) {
            AssetPool.getSound("assets/sounds/tunnel.wav").play();
            if (this.type == PlayerType.BIG) {
                this.type = PlayerType.FIRE;
                this.machine.trigger("StartFire");
            } else if (this.type == PlayerType.FIRE) {
                System.out.println("Collect 100 points!");
            }
        } else if (type == PlayerType.SMALL) {
            AssetPool.getSound("assets/sounds/tunnel.wav").play();
            this.type = PlayerType.SMALL;
            this.machine.trigger("StartBig");
            this.machine.trigger("StartSmall");
            this.gameObject.transform.scale.y = 32;
            bounds.setHeight(31);
            immunityLeft = immunityTime;
        } else if (type == PlayerType.SUN_SPARK) {
            AssetPool.getSound("assets/sounds/theme.wav").stop();
            AssetPool.getSound("assets/sounds/invincible.wav").play();
            sunSparkPower = true;
            invincibilityLeft = invinciblityTime;
        }
    }

    public boolean hasSunSparkPower() {
        return sunSparkPower;
    }

    private void endSunSparkPower() {
        sunSparkPower = false;
        invincibilityLeft = 0;
        sprite.color.x = 1;
        sprite.color.y = 1;
        sprite.color.z = 1;
        AssetPool.getSound("assets/sounds/invincible.wav").stop();
    }

    /** Hop off an enemy that was just stomped. */
    public void bounce() {
        rb.velocity.y = 350;
        onGround = false;
    }

    @Override
    public Component copy() {
        return new PlayerController();
    }

    @Override
    public void start() {
        this.machine = gameObject.getComponent(AnimationMachine.class);
        this.rb = gameObject.getComponent(Rigidbody.class);
        this.sprite = gameObject.getComponent(SpriteRenderer.class);
        this.bounds = gameObject.getComponent(BoxBounds.class);
        this.camera = Window.getScene().camera;
    }

    @Override
    public void update(double dt) {
        if (Window.getScene() instanceof LevelEditorScene) return;

        if (gameObject.transform.position.y < Constants.CAMERA_OFFSET_Y_1 + Constants.TILE_HEIGHT && gameObject.transform.position.y > Constants.CAMERA_OFFSET_Y_1) {
            die();
        }

        // The underground has no floor below the screen: falling out of it is fatal.
        if (!isDead && gameObject.transform.position.y < Constants.CAMERA_OFFSET_Y_2 - Constants.TILE_HEIGHT) {
            die();
        }

        if (doWinAnimation) {
            if (slidingDown) {
                if (triggerSlideAnim) {
                    machine.trigger("StartSlide");
                    gameObject.transform.scale.x = -32;
                    gameObject.transform.position.x += 32;
                    rb.acceleration.x = 0;
                    triggerSlideAnim = false;
                }
                rb.velocity.x = 0;
                rb.velocity.y = -150;
            } else {
                if (triggerRunAnim) {
                    AssetPool.getSound("assets/sounds/stage_clear.wav").play();
                    machine.trigger("StartRunning");
                    triggerRunAnim = false;
                }
                gameObject.transform.scale.x = 32;
                rb.acceleration.x = 1000;
                runTime -= dt;
                if (runTime < 0) {
                    Window.getWindow().completeLevel();
                }
            }
            return;
        }

        if (invincibilityLeft > 0) {
            if (changeColorTimeLeft < 0) {
                currentColor = (currentColor + 1) % 3;
                if (currentColor == 0) {
                    sprite.color.x = 1;
                    sprite.color.y = 0.4f;
                    sprite.color.z = 0.8f;
                } else if (currentColor == 1) {
                    sprite.color.x = 0.8f;
                    sprite.color.y = 0.4f;
                    sprite.color.z = 1;
                } else if (currentColor == 2) {
                    sprite.color.x = 0.7f;
                    sprite.color.y = 0.4f;
                    sprite.color.z = 1;
                }
                changeColorTimeLeft = changeColorTime;
            } else {
                changeColorTimeLeft -= dt;
            }
        } else if (sunSparkPower) {
            endSunSparkPower();
            AssetPool.getSound("assets/sounds/theme.wav").play();
        }

        if (immunityLeft > 0 && flashLeft < 0) {
            if (sprite.color.w < 1) {
                sprite.color.w = 1;
            } else {
                sprite.color.w = 0.5f;
            }
            flashLeft = flashTime;
        } else if (sprite.color.w < 1) {
            sprite.color.w = 1;
        }

        if (isDead) {
            if (movingUp && gameObject.transform.position.y < maxDeathY) {
                rb.acceleration.y = 3000;
            } else {
                rb.acceleration.y = -100;
                movingUp = false;
                if (deadAnimTime < 0) {
                    Window.getWindow().failLevel();
                }
                deadAnimTime -= dt;
            }
            return;
        }

        // The screen only scrolls forward, so its left edge is a wall.
        if (gameObject.transform.position.x < camera.position().x) {
            gameObject.transform.position.x = camera.position().x;
            rb.velocity.x = 0;
        }

        if (this.camera.position().x < this.gameObject.transform.position.x - Constants.CAMERA_OFFSET_X) {
            this.camera.position().x = this.gameObject.transform.position.x - Constants.CAMERA_OFFSET_X;
        }

        if (this.gameObject.transform.position.y < Constants.CAMERA_OFFSET_Y_1 && camera.position().y != Constants.CAMERA_OFFSET_Y_2) {
            Window.getWindow().setColor(Constants.COLOR_BLACK);
            this.camera.position().y = Constants.CAMERA_OFFSET_Y_2;
        } else if (this.gameObject.transform.position.y > Constants.CAMERA_OFFSET_Y_1 && camera.position().y != Constants.CAMERA_OFFSET_Y_1) {
            Window.getWindow().setColor(Constants.CAVE_COLOR);
            this.camera.position().y = Constants.CAMERA_OFFSET_Y_1;
        }

        if ((KeyListener.isKeyPressed(GLFW_KEY_S) || KeyListener.isKeyPressed(GLFW_KEY_DOWN) || MouseListener.mouseButtonDown(GLFW_MOUSE_BUTTON_1)) && this.type == PlayerType.FIRE) {
            if (fireballCooldownTime < 0) {
                GameObject fireball = Prefabs.FIREBALL();
                if (this.gameObject.transform.scale.x > 0) {
                    fireball.transform.position.x = this.gameObject.transform.position.x + this.gameObject.transform.scale.x;
                } else {
                    fireball.transform.position.x = this.gameObject.transform.position.x - fireball.transform.scale.x;
                }
                fireball.transform.position.y = this.gameObject.transform.position.y + (this.gameObject.transform.scale.y / 2.0f);
                fireball.getComponent(Rigidbody.class).acceleration.x = this.gameObject.transform.scale.x > 0 ? fireballSpeed : -fireballSpeed;
                fireball.getComponent(Rigidbody.class).acceleration.y = -30f;
                Window.getScene().safeAddGameObject(fireball);
                fireballCooldownTime = fireballCooldown;
            }
        }

        if (KeyListener.isKeyPressed(GLFW_KEY_RIGHT) || KeyListener.isKeyPressed(GLFW_KEY_D)) {
            rb.acceleration.x = runSpeed;
            if (gameObject.transform.scale.x < 0) {
                gameObject.transform.scale.x *= -1;
            }
            if (onGround) {
                machine.trigger("StartRunning");
            }
        } else if (KeyListener.isKeyPressed(GLFW_KEY_LEFT) || KeyListener.isKeyPressed(GLFW_KEY_A)) {
            rb.acceleration.x = -runSpeed;
            if (gameObject.transform.scale.x > 0) {
                gameObject.transform.scale.x *= -1;
            }
            if (onGround) {
                machine.trigger("StartRunning");
            }
        } else if (onGround) {
            rb.acceleration.x = 0;
            machine.trigger("StartIdle");
        }

        // Falling off a ledge means there is nothing to jump from.
        if (rb.velocity.y < -60) {
            onGround = false;
        }

        boolean jumpKey = KeyListener.isKeyPressed(GLFW_KEY_SPACE) || KeyListener.isKeyPressed(GLFW_KEY_UP)
                || KeyListener.isKeyPressed(GLFW_KEY_W);
        if (jumpKey && onGround) {
            AssetPool.getSound("assets/sounds/jump-small.wav").play();
            onGround = false;
            rb.acceleration.y = jumpSpeed;
            machine.trigger("StartJumping");
        } else {
            rb.acceleration.y = 0;
        }

        immunityLeft -= dt;
        flashLeft -= dt;
        fireballCooldownTime -= dt;
        invincibilityLeft -= dt;
    }

    public void win(boolean extraLife) {
        if (doWinAnimation) return;
        if (sunSparkPower) endSunSparkPower();

        AssetPool.getSound("assets/sounds/theme.wav").stop();
        AssetPool.getSound("assets/sounds/exit_post.wav").play();
        if (extraLife) {
            lives++;
            System.out.println("Extra life!");
        }
        doWinAnimation = true;
    }

    @Override
    public void collision(Collision collision) {
        if (doWinAnimation && collision.side == Collision.CollisionSide.BOTTOM) {
            slidingDown = false;
            return;
        }

        if (collision.side == Collision.CollisionSide.BOTTOM) {
            onGround = true;
        }
    }

    @Override
    public String serialize(int tabSize) {
        StringBuilder builder = new StringBuilder();

        builder.append(beginObjectProperty("PlayerController", tabSize));
        builder.append(closeObjectProperty(tabSize));

        return builder.toString();
    }

    public void damage() {
        if (immunityLeft > 0 || invincibilityLeft > 0) return;

        if (type == PlayerType.SMALL) {
            die();
        } else if (type == PlayerType.BIG || type == PlayerType.FIRE) {
            setState(PlayerType.SMALL);
        }
    }

    public void die() {
        if (isDead) return;
        if (sunSparkPower) endSunSparkPower();
        AssetPool.getSound("assets/sounds/theme.wav").stop();
        AssetPool.getSound("assets/sounds/hero_die.wav").play();
        setState(PlayerType.SMALL);
        machine.trigger("Die");
        isDead = true;
        maxDeathY = gameObject.transform.position.y + deathYJumpHeight;
        rb.acceleration.x = 0;
        rb.velocity.x = 0;
        gameObject.getComponent(BoxBounds.class).setTrigger(true);
        gameObject.zIndex = 10;
    }

    public static PlayerController deserialize() {
        Parser.consumeEndObjectProperty();

        return new PlayerController();
    }
}

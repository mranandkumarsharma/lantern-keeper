package com.component;

import com.component.enums.PlayerType;
import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.Component;
import com.jade.LevelEditorScene;
import com.jade.Window;
import com.physics.BoxBounds;
import com.physics.Collision;
import com.physics.Trigger;
import com.util.Constants;

public class BeetleAI extends Component {
    private boolean goingLeft = true;
    private boolean isShell = false;
    private boolean isShellMoving = false;

    private float speed = 40;
    // Ignore the player briefly after a stomp or kick, while the two still overlap.
    private float contactCooldown = 0;

    public BeetleAI() {

    }

    @Override
    public void update(double dt) {
        if (Window.getScene() instanceof LevelEditorScene) return;

        if (gameObject.transform.position.y < Constants.CAMERA_OFFSET_Y_1 + Constants.TILE_HEIGHT && Window.getScene().camera.position().y != Constants.CAMERA_OFFSET_Y_2) {
            Window.getScene().deleteGameObject(this.gameObject);
            return;
        }

        contactCooldown -= dt;

        if (!isShell) {
            // Walking beetles patrol; a kicked shell still slides into gaps.
            if (Window.getScene().atLedge(gameObject, goingLeft)) {
                if (!Window.getScene().atLedge(gameObject, !goingLeft)) {
                    goingLeft = !goingLeft;
                    gameObject.transform.scale.x *= -1;
                }
            } else if (goingLeft) {
                this.gameObject.transform.position.x -= speed * Window.getWindow().difficulty().enemySpeed * dt;
            } else {
                this.gameObject.transform.position.x += speed * Window.getWindow().difficulty().enemySpeed * dt;
            }
        } else if (isShellMoving) {
            if (goingLeft) {
                this.gameObject.transform.position.x -= speed * dt * 5;
            } else {
                this.gameObject.transform.position.x += speed * dt * 5;
            }
        }
    }

    @Override
    public void collision(Collision coll) {
        if (coll.side == Collision.CollisionSide.LEFT) {
            if (coll.gameObject.getComponent(PlayerController.class) != null) coll.gameObject.getComponent(PlayerController.class).damage();

            goingLeft = false;
            gameObject.transform.scale.x *= -1;
        } else if (coll.side == Collision.CollisionSide.RIGHT) {
            if (coll.gameObject.getComponent(PlayerController.class) != null) coll.gameObject.getComponent(PlayerController.class).damage();

            goingLeft = true;
            gameObject.transform.scale.x *= -1;
        } else if (coll.side == Collision.CollisionSide.TOP && !isShell && coll.gameObject.getComponent(PlayerController.class) != null) {
            turnIntoShell();
            coll.gameObject.getComponent(PlayerController.class).bounce();
        }
    }

    @Override
    public void trigger(Trigger trigger) {
        if (trigger.gameObject.getComponent(MiteAI.class) != null) {
            trigger.gameObject.getComponent(MiteAI.class).die(false);
        } else if (trigger.gameObject.getComponent(PlayerController.class) != null) {
            touchShell(trigger.gameObject.getComponent(PlayerController.class));
        }
    }

    private void touchShell(PlayerController player) {
        if (contactCooldown > 0 || player.hasSunSparkPower()) return;
        contactCooldown = 0.3f;

        float playerX = player.gameObject.transform.position.x;
        boolean fromAbove = player.gameObject.transform.position.y >
                gameObject.getComponent(BoxBounds.class).getCenterY();
        if (!isShellMoving) {
            // Kick it away from the player.
            isShellMoving = true;
            goingLeft = playerX > gameObject.transform.position.x;
            AssetPool.getSound("assets/sounds/kick.wav").play();
        } else if (fromAbove) {
            isShellMoving = false;
            player.bounce();
        } else {
            player.damage();
        }
    }

    public void turnIntoShell() {
        AssetPool.getSound("assets/sounds/stomp.wav").play();
        this.gameObject.getComponent(AnimationMachine.class).trigger("StartSpin");
        this.gameObject.getComponent(BoxBounds.class).setTrigger(true);
        this.isShell = true;
        this.contactCooldown = 0.3f;
    }

    @Override
    public Component copy() {
        return new BeetleAI();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("BeetleAI", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static BeetleAI deserialize() {
        Parser.consumeEndObjectProperty();

        return new BeetleAI();
    }
}

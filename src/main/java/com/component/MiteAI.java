package com.component;

import com.component.enums.PlayerType;
import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.Component;
import com.jade.LevelEditorScene;
import com.jade.Window;
import com.physics.Collision;
import com.util.Constants;

public class MiteAI extends Component {
    private boolean goingLeft = true;
    private boolean isDead = false;

    private float speed = 40;
    private float deadAnimTime = 0.2f;

    public MiteAI() {

    }

    @Override
    public void update(double dt) {
        if (Window.getScene() instanceof LevelEditorScene) return;

        if (gameObject.transform.position.y < Constants.CAMERA_OFFSET_Y_1 + Constants.TILE_HEIGHT && Window.getScene().camera.position().y != Constants.CAMERA_OFFSET_Y_2) {
            Window.getScene().deleteGameObject(this.gameObject);
            return;
        }

        if (!isDead) {
            // Patrol: turn round at a ledge instead of walking into the gap.
            if (Window.getScene().atLedge(gameObject, goingLeft)) {
                if (!Window.getScene().atLedge(gameObject, !goingLeft)) goingLeft = !goingLeft;
            } else if (goingLeft) {
                this.gameObject.transform.position.x -= speed * Window.getWindow().difficulty().enemySpeed * dt;
            } else {
                this.gameObject.transform.position.x += speed * Window.getWindow().difficulty().enemySpeed * dt;
            }
        } else {
            if (deadAnimTime <= 0) {
                Window.getScene().deleteGameObject(gameObject);
            }
            deadAnimTime -= dt;
        }
    }

    @Override
    public void collision(Collision coll) {
        if (isDead) return;
        if (coll.side == Collision.CollisionSide.LEFT) {
            if (coll.gameObject.getComponent(PlayerController.class) != null) coll.gameObject.getComponent(PlayerController.class).damage();
            if (coll.gameObject.getComponent(PlayerController.class) != null && coll.gameObject.getComponent(PlayerController.class).hasSunSparkPower()) die(false);

            goingLeft = false;
        } else if (coll.side == Collision.CollisionSide.TOP && coll.gameObject.getComponent(PlayerController.class) != null) {
            coll.gameObject.getComponent(PlayerController.class).bounce();
            die(true);
        } else if (coll.side == Collision.CollisionSide.RIGHT) {
            if (coll.gameObject.getComponent(PlayerController.class) != null) coll.gameObject.getComponent(PlayerController.class).damage();
            if (coll.gameObject.getComponent(PlayerController.class) != null && coll.gameObject.getComponent(PlayerController.class).hasSunSparkPower()) die(false);

            goingLeft = true;
        }
    }

    public void die(boolean spriteAnimation) {
        if (isDead) return;
        if (spriteAnimation) {
            AssetPool.getSound("assets/sounds/stomp.wav").play();
            isDead = true;
            gameObject.getComponent(AnimationMachine.class).trigger("StartSquash");
        } else {
            AssetPool.getSound("assets/sounds/kick.wav").play();
            isDead = true;
            gameObject.transform.scale.y *= -1;
        }
    }

    @Override
    public Component copy() {
        return new MiteAI();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("MiteAI", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static MiteAI deserialize() {
        Parser.consumeEndObjectProperty();

        return new MiteAI();
    }
}

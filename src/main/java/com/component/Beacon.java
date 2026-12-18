package com.component;

import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.Component;
import com.jade.LevelScene;
import com.jade.Window;
import com.physics.Trigger;

/** A cold brazier. Passing it lights it for good and refills the lantern. */
public class Beacon extends Component {
    private boolean lit = false;

    public boolean isLit() {
        return lit;
    }

    @Override
    public void trigger(Trigger trigger) {
        if (lit || !(Window.getScene() instanceof LevelScene)
                || trigger.gameObject.getComponent(PlayerController.class) == null) {
            return;
        }
        lit = true;
        gameObject.getComponent(SpriteRenderer.class).sprite = (Sprite) AssetPool
                .getSpritesheet("assets/spritesheets/beacon.png").sprites.get(1);
        AssetPool.getSound("assets/sounds/powerup.wav").play();
        ((LevelScene) Window.getScene()).lantern().refill(1);
    }

    @Override
    public Component copy() {
        return new Beacon();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("Beacon", tabSize) + closeObjectProperty(tabSize);
    }

    public static Beacon deserialize() {
        Parser.consumeEndObjectProperty();
        return new Beacon();
    }
}

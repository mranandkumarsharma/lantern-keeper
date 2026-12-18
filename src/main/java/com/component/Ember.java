package com.component;

import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.Component;
import com.jade.Window;
import com.physics.Trigger;

public class Ember extends Component {
    private boolean doCollectAnimation = false;
    private float distanceY = 20;

    private float alphaSpeed = 10;
    private float speed = 120f;
    private float maxY;

    private SpriteRenderer renderer;
    private AnimationMachine machine;

    @Override
    public void start() {
        this.maxY = this.gameObject.transform.position.y + distanceY;
        this.renderer = gameObject.getComponent(SpriteRenderer.class);
        this.machine = gameObject.getComponent(AnimationMachine.class);
    }

    public void collect() {
        if (doCollectAnimation) return;
        AssetPool.getSound("assets/sounds/ember.wav").play();
        this.doCollectAnimation = true;
        // Embers are embers: each one feeds the lantern.
        if (Window.getScene() instanceof com.jade.LevelScene) {
            ((com.jade.LevelScene) Window.getScene()).lantern().refill(0.2f);
        }
        this.machine.trigger("CollectEmber");
        System.out.println("Collect ember!");
    }

    @Override
    public void trigger(Trigger trigger) {
        if (trigger.gameObject.getComponent(PlayerController.class) != null) {
            collect();
        }
    }

    @Override
    public void update(double dt) {
        if (doCollectAnimation) {
            this.gameObject.transform.position.y += speed * dt;
            this.renderer.color.w -= alphaSpeed * dt;
            if (this.gameObject.transform.position.y > this.maxY) {
                Window.getScene().deleteGameObject(this.gameObject);
            }
        }
    }

    @Override
    public Component copy() {
        return new Ember();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("Ember", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static Ember deserialize() {
        Parser.consumeEndObjectProperty();

        return new Ember();
    }
}

package com.component.bricks;

import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.Component;
import com.jade.GameObject;

public class EmberBrick extends Brick {

    @Override
    public void brickHit(GameObject player) {

    }

    @Override
    public Component copy() {
        return new EmberBrick();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("EmberBrick", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static EmberBrick deserialize() {
        Parser.consumeEndObjectProperty();

        return new EmberBrick();
    }
}

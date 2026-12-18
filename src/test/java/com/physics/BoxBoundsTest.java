package com.physics;

import com.component.Rigidbody;
import com.dataStructure.Transform;
import com.jade.GameObject;
import org.joml.Vector2f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BoxBoundsTest {
    private static BoxBounds box(float x, float y, boolean fixed) {
        GameObject object = new GameObject("box", new Transform(new Vector2f(x, y)), 0);
        BoxBounds bounds = new BoxBounds(32, 32, fixed, false);
        object.addComponent(bounds);
        if (!fixed) object.addComponent(new Rigidbody());
        bounds.calculateCenter();
        return bounds;
    }

    @Test
    void landingPushesUpAndStopsTheFall() {
        BoxBounds mover = box(0, 28, false);
        mover.gameObject.getComponent(Rigidbody.class).velocity.y = -100;

        Collision collision = mover.resolveCollision(box(0, 0, true));

        assertEquals(Collision.CollisionSide.BOTTOM, collision.side);
        assertEquals(32, mover.gameObject.transform.position.y);
        assertEquals(0, mover.gameObject.getComponent(Rigidbody.class).velocity.y);
    }

    @Test
    void walkingIntoAWallPushesSideways() {
        BoxBounds mover = box(36, 0, false);

        Collision collision = mover.resolveCollision(box(64, 0, true));

        assertEquals(Collision.CollisionSide.RIGHT, collision.side);
        assertEquals(32, mover.gameObject.transform.position.x);
    }

    @Test
    void separateBoxesDoNotTouch() {
        assertFalse(BoxBounds.checkCollision(box(0, 0, false), box(100, 0, true)));
    }
}

package com.component;

import com.component.enums.PlayerType;
import com.file.Parser;
import com.jade.Component;
import com.jade.Window;
import com.physics.Trigger;

public class SunSpark extends Component {

    @Override
    public void update(double dt) {

    }

    @Override
    public void trigger(Trigger trigger) {
        if (trigger.gameObject.getComponent(PlayerController.class) != null) {
            trigger.gameObject.getComponent(PlayerController.class).setState(PlayerType.SUN_SPARK);
            Window.getScene().deleteGameObject(this.gameObject);
        }
    }

    @Override
    public Component copy() {
        return new SunSpark();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("SunSpark", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static SunSpark deserialize() {
        Parser.consumeEndObjectProperty();

        return new SunSpark();
    }
}

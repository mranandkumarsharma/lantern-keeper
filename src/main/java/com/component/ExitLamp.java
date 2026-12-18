package com.component;

import com.file.Parser;
import com.jade.Component;
import com.physics.Trigger;

public class ExitLamp extends Component {
    @Override
    public void trigger(Trigger trigger) {
        if (trigger.gameObject.getComponent(PlayerController.class) != null) {
            trigger.gameObject.getComponent(PlayerController.class).win(true);
        }
    }

    @Override
    public Component copy() {
        return new ExitLamp();
    }

    @Override
    public String serialize(int tabSize) {
        return beginObjectProperty("ExitLamp", tabSize) +
                closeObjectProperty(tabSize);
    }

    public static ExitLamp deserialize() {
        Parser.consumeEndObjectProperty();

        return new ExitLamp();
    }
}

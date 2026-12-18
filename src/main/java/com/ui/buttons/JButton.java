package com.ui.buttons;

import com.jade.MouseListener;
import com.jade.Window;
import com.ui.JComponent;


public abstract class JButton extends JComponent {

    public abstract void clicked();

    @Override
    public void update(double dt) {
        if (MouseListener.mouseClicked() && mouseInButton()) {
            clicked();
        }
    }
}

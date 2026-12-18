package com.component;

import com.dataStructure.AssetPool;
import com.file.Parser;
import com.jade.*;
import com.physics.Collision;
import com.ui.JWindow;
import com.util.Constants;
import org.joml.Vector2f;

import java.util.logging.Level;

import static org.lwjgl.glfw.GLFW.*;

public class Tunnel extends Component {
    private static int NUM_TUNNELS = 0;
    private static int SELECTED_ENTRANCE = -1;
    private int id;
    private boolean isEntrance;
    // 0 = down, 1 = up, 2 = right, 3 = left
    private int type;

    private boolean isSelected = false;

    private int otherTunnelId = -1;
    private JWindow tunnelSelectionWindow;
    private GameObject otherTunnel = null;

    public Tunnel(boolean isEntrance, int type) {
        this.id = Tunnel.NUM_TUNNELS;
        Tunnel.NUM_TUNNELS++;
        this.isEntrance = isEntrance;
        this.type = type;
    }

    public Tunnel(boolean isEntrance, int type, int id) {
        this.id = id;
        this.isEntrance = isEntrance;
        this.type = type;
        if (this.id >= NUM_TUNNELS) {
            NUM_TUNNELS = this.id + 1;
        }
    }

    public Tunnel(boolean isEntrance, int type, int id, int otherTunnelId) {
        this.isEntrance = isEntrance;
        this.id = id;
        this.otherTunnelId = otherTunnelId;
        this.type = type;
        if (this.id >= NUM_TUNNELS) {
            NUM_TUNNELS = this.id + 1;
        }
    }

    @Override
    public void start() {
        if (Window.getScene() instanceof LevelEditorScene) {
            updateColor();
            this.tunnelSelectionWindow = Window.getScene().getJWindow("Exit Tunnel Selection");
        }

        if (otherTunnelId == -1 && !isEntrance) {
            for (GameObject go : Window.getScene().getGameObjectsWithComponent(Tunnel.class)) {
                if (go.getComponent(Tunnel.class).getID() == Tunnel.SELECTED_ENTRANCE) {
                    this.otherTunnelId = go.getComponent(Tunnel.class).getID();
                    go.getComponent(Tunnel.class).setOtherTunnel(this.id);
                    break;
                }
            }
        } else if (otherTunnel == null) {
            findOtherTunnel();
        }
    }

    private void findOtherTunnel() {
        for (GameObject go : Window.getScene().getGameObjectsWithComponent(Tunnel.class)) {
            if (go.getComponent(Tunnel.class).getID() == otherTunnelId) {
                this.otherTunnel = go;
                break;
            }
        }
    }

    private void updateColor() {
        if (isEntrance) {
            gameObject.getComponent(SpriteRenderer.class).color = Constants.COLOR_PURPLE;
        }
        else {
            gameObject.getComponent(SpriteRenderer.class).color = Constants.COLOR_ORANGE;
        }
    }

    @Override
    public void collision(Collision coll) {
        if (!isEntrance) return;

        PlayerController playerController = coll.gameObject.getComponent(PlayerController.class);
        if (playerController != null) {
            if (otherTunnel == null) findOtherTunnel();
            if (otherTunnel == null) return; // no exit linked yet
            Tunnel other = otherTunnel.getComponent(Tunnel.class);
            if (coll.side == Collision.CollisionSide.TOP && this.type == 1 && (KeyListener.isKeyPressed(GLFW_KEY_DOWN) || KeyListener.isKeyPressed(GLFW_KEY_S))) {
                teleport(playerController, other);
            } else if (coll.side == Collision.CollisionSide.BOTTOM && this.type == 0 && (KeyListener.isKeyPressed(GLFW_KEY_UP) || KeyListener.isKeyPressed(GLFW_KEY_W))) {
                teleport(playerController, other);
            } else if (coll.side == Collision.CollisionSide.RIGHT && this.type == 2 && (KeyListener.isKeyPressed(GLFW_KEY_LEFT) || KeyListener.isKeyPressed(GLFW_KEY_A))) {
                teleport(playerController, other);
            } else if (coll.side == Collision.CollisionSide.LEFT && this.type == 3 && (KeyListener.isKeyPressed(GLFW_KEY_RIGHT) || KeyListener.isKeyPressed(GLFW_KEY_D))) {
                teleport(playerController, other);
            }
        }
    }

    private void teleport(PlayerController player, Tunnel tunnel) {
        AssetPool.getSound("assets/sounds/tunnel.wav").play();
        if (tunnel.type == 0) {
            player.gameObject.transform.position.x = tunnel.gameObject.transform.position.x;
            player.gameObject.transform.position.y = tunnel.gameObject.transform.position.y - player.gameObject.transform.scale.y;
        } else if (tunnel.type == 1) {
            player.gameObject.transform.position.x = tunnel.gameObject.transform.position.x;
            player.gameObject.transform.position.y = tunnel.gameObject.transform.position.y + tunnel.gameObject.transform.scale.y;
        } else if (tunnel.type == 3) {
            player.gameObject.transform.position.x = tunnel.gameObject.transform.position.x - player.gameObject.transform.scale.x;
            player.gameObject.transform.position.y = tunnel.gameObject.transform.position.y;
        } else if (tunnel.type == 2) {
            player.gameObject.transform.position.x = tunnel.gameObject.transform.position.x + tunnel.gameObject.transform.scale.x;
            player.gameObject.transform.position.y = tunnel.gameObject.transform.position.y;
        }

        // An exit behind the screen would leave the player outside it.
        Camera camera = Window.getScene().camera;
        if (player.gameObject.transform.position.x < camera.position().x) {
            camera.position().x = Math.max(0, player.gameObject.transform.position.x - Constants.CAMERA_OFFSET_X);
        }
    }

    public boolean isEntrance() {
        return this.isEntrance;
    }

    public void setOtherTunnel(int id) {
        this.otherTunnelId = id;
    }

    public void blockSelected() {
        this.isSelected = true;
        if (this.otherTunnelId == -1 && isEntrance) {
            Vector2f newPos = new Vector2f(this.gameObject.transform.position.x, this.gameObject.transform.position.y + this.gameObject.transform.scale.y);
            this.tunnelSelectionWindow.setPosition(Window.getScene().camera.worldToScreen(newPos));
            Tunnel.SELECTED_ENTRANCE = this.id;
        }
    }

    public void blockDeselected() {
        this.isSelected = false;
        updateColor();
        this.tunnelSelectionWindow.setPosition(new Vector2f(-1000, 0));
        if (Window.getScene() instanceof LevelEditorScene) {
            LevelEditorScene scene = (LevelEditorScene) Window.getScene();
            scene.mouseCursor.getComponent(LevelEditorControls.class).gameObjectRemoved();
        }
    }

    public int getID() {
        return this.id;
    }

    public int getType() {
        return this.type;
    }

    @Override
    public Component copy() {
        return new Tunnel(isEntrance, this.type, this.id, this.otherTunnelId);
    }

    @Override
    public String serialize(int tabSize) {
        StringBuilder builder = new StringBuilder();

        builder.append(beginObjectProperty("Tunnel", tabSize));

        builder.append(addIntProperty("ID", this.id, tabSize + 1, true, true));
        builder.append(addIntProperty("OtherTunnelID", this.otherTunnelId, tabSize + 1, true, true));
        builder.append(addIntProperty("Type", this.type, tabSize + 1, true, true));
        builder.append(addBooleanProperty("IsEntrance", this.isEntrance, tabSize + 1, true, false));

        builder.append(closeObjectProperty(tabSize));

        return builder.toString();
    }

    public static Tunnel deserialize() {
        int id = Parser.consumeIntProperty("ID");
        Parser.consume(',');

        int otherTunnelId = Parser.consumeIntProperty("OtherTunnelID");
        Parser.consume(',');

        int type = Parser.consumeIntProperty("Type");
        Parser.consume(',');

        boolean isEntrance = Parser.consumeBooleanProperty("IsEntrance");
        Parser.consumeEndObjectProperty();

        return new Tunnel(isEntrance, type, id, otherTunnelId);
    }
}

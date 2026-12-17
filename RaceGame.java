/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
/**
 *
 * @author joker
 */
public class RaceGame {
    abstract class TrackObject {

    private final double x, y, radius;

    protected TrackObject(double x, double y, double radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public abstract void applyEffect(Vehicle v);
    public abstract String getLabel();
    public abstract String getColorCode();

    public boolean isTouching(Vehicle v) {
        return Math.hypot(v.getX() - x, v.getY() - y) < radius + 10;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
}
class Obstacle extends TrackObject {
    Obstacle(double x, double y) { super(x, y, 12); }
    @Override public void applyEffect(Vehicle v) { v.onCollision(); }
    @Override public String getLabel() { return "X"; }
    @Override public String getColorCode() { return "#ff8c00"; }
}

class Boost extends TrackObject {
    Boost(double x, double y) { super(x, y, 13); }
    @Override public void applyEffect(Vehicle v) { v.boost(2.0); }
    @Override public String getLabel() { return "B"; }
    @Override public String getColorCode() { return "#ffe600"; }
}

class OilSpill extends TrackObject {
    OilSpill(double x, double y) { super(x, y, 18); }
    @Override public void applyEffect(Vehicle v) { v.slip(1.0); }
    @Override public String getLabel() { return "OIL"; }
    @Override public String getColorCode() { return "#101018"; }
}

// ===================== TRACK =====================
record Checkpoint(double x, double y, double width, double height) {
    boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }
}

class Track {

    static final double WIDTH = 900;
    static final double HEIGHT = 640;
    static final double CENTER_X = 450;
    static final double CENTER_Y = 320;
    static final double OUTER_RX = 350;
    static final double OUTER_RY = 255;
    static final double INNER_RX = 215;
    static final double INNER_RY = 140;

    private final List<Checkpoint> checkpoints = List.of(
            new Checkpoint(665, 310, 135, 20),
            new Checkpoint(440, 460, 20, 115),
            new Checkpoint(100, 310, 135, 20),
            new Checkpoint(290, 80, 20, 150));

    private final List<TrackObject> objects = List.of(
            new Obstacle(650, 160),
            new Obstacle(480, 535),
            new Obstacle(180, 390),
            new Boost(735, 365),
            new Boost(260, 175),
            new OilSpill(610, 485),
            new OilSpill(165, 255));

    boolean isOnRoad(double x, double y) {
        double dx = x - CENTER_X;
        double dy = y - CENTER_Y;
        return Math.hypot(dx / OUTER_RX, dy / OUTER_RY) <= 1
                && Math.hypot(dx / INNER_RX, dy / INNER_RY) >= 1;
    }

    boolean crossedFinish(double oldX, double newX, double y) {
        return oldX < CENTER_X && newX >= CENTER_X
                && y >= CENTER_Y - OUTER_RY && y <= CENTER_Y - INNER_RY;
    }

    List<Checkpoint> getCheckpoints() { return checkpoints; }
    List<TrackObject> getObjects() { return objects; }
}
}

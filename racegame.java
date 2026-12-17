/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lab2;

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
 * @author original store
 */
public class racegame {
    

// ===================== MAIN =====================
public class Main extends Application {

    private final StackPane container = new StackPane();
    private RaceScreen raceScreen;

    
    public void start(Stage stage) {
        Scene scene = new Scene(container, Track.WIDTH, Track.HEIGHT);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (raceScreen != null) {
                raceScreen.keyPressed(e.getCode());
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> {
            if (raceScreen != null) {
                raceScreen.keyReleased(e.getCode());
            }
        });
        showMenu();
        stage.setTitle("Top Down Racing");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public void showMenu() {
        stopRace();
        container.getChildren().setAll(new MenuScreen(this).getRoot());
    }

    public void showRace(String type1, String type2, int laps) {
        stopRace();
        raceScreen = new RaceScreen(this, type1, type2, laps);
        container.getChildren().setAll(raceScreen.getRoot());
        container.requestFocus();
        raceScreen.start();
    }

    private void stopRace() {
        if (raceScreen != null) {
            raceScreen.stop();
            raceScreen = null;
        }
    }

    public static Vehicle createVehicle(String type) {
        return switch (type) {
            case "Truck" -> new Truck();
            case "Bike" -> new Bike();
            default -> new SportsCar();
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// ===================== VEHICLES =====================
abstract class Vehicle {

    private final String typeName;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private double x, y, angle, speed;
    private int laps, nextCheckpoint;
    private double boostTime, oilTime, unstableTime;
    private final Set<TrackObject> touching = new HashSet<>();

    protected Vehicle(String typeName, double maxSpeed, double acceleration, double handling) {
        this.typeName = typeName;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    public abstract void onCollision();

    public abstract String getSpecialEffect();

    public void placeAt(double startX, double startY) {
        x = startX;
        y = startY;
    }

    public void update(PlayerInput input, double dt, boolean onRoad) {
        double limit = boostTime > 0 ? maxSpeed * 1.4 : maxSpeed;

        if (oilTime <= 0) {   // on oil: no control, keep sliding
            if (input.up()) {
                speed += acceleration * dt;
            }
            if (input.down()) {
                speed -= acceleration * 1.3 * dt;
            }
            if (!input.up() && !input.down()) {
                speed *= Math.pow(0.98, dt * 60);
            }
            double turn = handling * Math.min(1.0, Math.abs(speed) / 80.0);
            if (unstableTime > 0) {
                turn *= 0.35;
            }
            if (speed < 0) {
                turn = -turn;
            }
            if (input.left()) {
                angle -= turn * dt;
            }
            if (input.right()) {
                angle += turn * dt;
            }
        }

        speed = Math.max(-maxSpeed * 0.4, Math.min(speed, limit));

        if (!onRoad && Math.abs(speed) > maxSpeed * 0.3) {
            speed *= Math.pow(0.92, dt * 60);
        }

        x += Math.cos(angle) * speed * dt;
        y += Math.sin(angle) * speed * dt;

        if (boostTime > 0) {
            boostTime -= dt;
            if (boostTime <= 0) {
                speed = Math.min(speed, maxSpeed);
            }
        }
        oilTime = Math.max(0, oilTime - dt);
        unstableTime = Math.max(0, unstableTime - dt);
    }

    public void keepInside(double width, double height) {
        double newX = Math.max(15, Math.min(x, width - 15));
        double newY = Math.max(15, Math.min(y, height - 15));
        if (newX != x || newY != y) {
            speed = 0;
            x = newX;
            y = newY;
        }
    }

    public void interactWith(TrackObject object) {
        if (object.isTouching(this)) {
            if (touching.add(object)) {
                object.applyEffect(this);
            }
        } else {
            touching.remove(object);
        }
    }

    public void multiplySpeed(double factor) {
        speed *= Math.max(0, Math.min(factor, 1));
    }

    public void boost(double seconds) {
        boostTime = seconds;
        speed = Math.min(speed + 90, maxSpeed * 1.4);
    }

    public void slip(double seconds) { oilTime = seconds; }
    protected void loseControl(double seconds) { unstableTime = seconds; }
    public void passCheckpoint() { nextCheckpoint++; }

    public void completeLap() {
        laps++;
        nextCheckpoint = 0;
    }

    public String getTypeName() { return typeName; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getAcceleration() { return acceleration; }
    public double getHandling() { return handling; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getAngle() { return angle; }
    public double getSpeed() { return speed; }
    public int getLaps() { return laps; }
    public int getNextCheckpoint() { return nextCheckpoint; }
    public boolean isBoosted() { return boostTime > 0; }
}

class SportsCar extends Vehicle {
    SportsCar() { super("Sports Car", 270, 190, 2.4); }

    
    public void onCollision() {
        multiplySpeed(0.55);
        loseControl(1.2);
    }

    
    public String getSpecialEffect() { return "Loses more control after hitting an obstacle"; }
}

class Truck extends Vehicle {
    Truck() { super("Truck", 190, 100, 1.8); }

    
    public void onCollision() { multiplySpeed(0.80); }

    
    public String getSpecialEffect() { return "Obstacles slow it down much less"; }
}

class Bike extends Vehicle {
    Bike() { super("Bike", 230, 145, 3.2); }

    
    public void onCollision() { multiplySpeed(0.30); }

    
    public String getSpecialEffect() { return "Hitting an obstacle costs more speed"; }
}

record PlayerInput(boolean up, boolean down, boolean left, boolean right) { }

}


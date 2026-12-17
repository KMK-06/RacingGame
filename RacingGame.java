/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package racinggame;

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

class Race {

    private final Track track = new Track();
    private final Vehicle player1, player2;
    private final int totalLaps;
    private double countdown = 4.0;
    private double time;
    private Vehicle winner;

    Race(Vehicle player1, Vehicle player2, int totalLaps) {
        this.player1 = player1;
        this.player2 = player2;
        this.totalLaps = totalLaps;
        player1.placeAt(Track.CENTER_X - 40, 100);
        player2.placeAt(Track.CENTER_X - 40, 145);
    }

    void update(PlayerInput input1, PlayerInput input2, double dt) {
        if (winner != null) {
            return;
        }
        countdown = Math.max(0, countdown - dt);
        if (countdown > 1) {
            return;
        }
        time += dt;
        move(player1, input1, dt);
        if (winner == null) {
            move(player2, input2, dt);
        }
    }

    private void move(Vehicle v, PlayerInput input, double dt) {
        double oldX = v.getX();
        v.update(input, dt, track.isOnRoad(v.getX(), v.getY()));
        v.keepInside(Track.WIDTH, Track.HEIGHT);

        for (TrackObject object : track.getObjects()) {
            v.interactWith(object);
        }

        List<Checkpoint> points = track.getCheckpoints();
        int next = v.getNextCheckpoint();
        if (next < points.size() && points.get(next).contains(v.getX(), v.getY())) {
            v.passCheckpoint();
        }
        if (v.getNextCheckpoint() == points.size()
                && track.crossedFinish(oldX, v.getX(), v.getY())) {
            v.completeLap();
            if (v.getLaps() >= totalLaps) {
                winner = v;
            }
        }
    }

    String getCountdownText() {
        if (countdown > 1) {
            return String.valueOf((int) Math.ceil(countdown - 1));
        }
        return countdown > 0 ? "GO!" : "";
    }

    String getWinnerName() { return winner == player1 ? "Player 1" : "Player 2"; }
    boolean isFinished() { return winner != null; }
    double getTime() { return time; }
    int getTotalLaps() { return totalLaps; }
    Track getTrack() { return track; }
    Vehicle getPlayer1() { return player1; }
    Vehicle getPlayer2() { return player2; }
}

// ===================== MENU SCREEN =====================
class MenuScreen {

    private final VBox root = new VBox(25);

    MenuScreen(Main app) {
        Label title = new Label("TOP DOWN RACING");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold;");

        ComboBox<String> choice1 = vehicleBox("Sports Car");
        ComboBox<String> choice2 = vehicleBox("Bike");

        HBox players = new HBox(40,
                playerPanel("Player 1 (W A S D)", choice1),
                playerPanel("Player 2 (Arrows)", choice2));
        players.setAlignment(Pos.CENTER);

        ComboBox<Integer> laps = new ComboBox<>();
        laps.getItems().addAll(1, 3, 5);
        laps.setValue(3);
        HBox lapsRow = new HBox(10, new Label("Laps:"), laps);
        lapsRow.setAlignment(Pos.CENTER);

        Button start = new Button("Start Race");
        start.setStyle("-fx-font-size: 18px;");
        start.setOnAction(e ->
                app.showRace(choice1.getValue(), choice2.getValue(), laps.getValue()));

        root.getChildren().addAll(title, players, lapsRow, start);
        root.setAlignment(Pos.CENTER);
    }

    private ComboBox<String> vehicleBox(String selected) {
        ComboBox<String> box = new ComboBox<>();
        box.getItems().addAll("Sports Car", "Truck", "Bike");
        box.setValue(selected);
        return box;
    }

    private VBox playerPanel(String name, ComboBox<String> box) {
        Label stats = new Label(describe(box.getValue()));
        stats.setWrapText(true);
        stats.setPrefSize(270, 100);
        box.setOnAction(e -> stats.setText(describe(box.getValue())));
        VBox panel = new VBox(10, new Label(name), box, stats);
        panel.setAlignment(Pos.CENTER);
        return panel;
    }

    private String describe(String type) {
        Vehicle v = Main.createVehicle(type);
        return "Top speed: " +

(int) v.getMaxSpeed()
                + "\nAcceleration: " + (int) v.getAcceleration()
                + "\nHandling: " + v.getHandling()
                + "\n" + v.getSpecialEffect();
    }

    VBox getRoot() { return root; }
}
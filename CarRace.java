/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package carrace;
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
 * @author minam
 */
public class CarRace {
private final Race race;
    private final Canvas canvas = new Canvas(Track.WIDTH, Track.HEIGHT);
    private final GraphicsContext gc = canvas.getGraphicsContext2D();
    private final StackPane root = new StackPane(canvas);
    private final Set<KeyCode> keys = new HashSet<>();
    private final AnimationTimer timer;
    private long lastTime;
    private boolean popupShown;
    private boolean showCheckpoints;

    RaceScreen(Main app, String type1, String type2, int laps) {
        race = new Race(Main.createVehicle(type1), Main.createVehicle(type2), laps);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double dt = lastTime == 0 ? 0 : (now - lastTime) / 1_000_000_000.0;
                lastTime = now;
                race.update(
                        input(KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D),
                        input(KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT),
                        Math.min(dt, 0.05));
                
                draw();
                if (race.isFinished() && !popupShown) {
                    showWinner(app, type1, type2, laps);
                }
            }
            
        };
    }

    private PlayerInput input(KeyCode up, KeyCode down, KeyCode left, KeyCode right) {
        return new PlayerInput(keys.contains(up), keys.contains(down),
                keys.contains(left), keys.contains(right));
    }

    void keyPressed(KeyCode code) {
        if (code == KeyCode.F1) {
            showCheckpoints = !showCheckpoints;
        }
        keys.add(code);
    }

    void keyReleased(KeyCode code) { keys.remove(code); }
    void start() { timer.start(); }
    void stop() { timer.stop(); }
    StackPane getRoot() { return root; }

    private void showWinner(Main app, String type1, String type2, int laps) {
        popupShown = true;

        Label message = new Label(race.getWinnerName() + " wins!\nTime: "
                + String.format("%.2f s", race.getTime()));
        message.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Button restart = new Button("Restart");
        restart.setOnAction(e -> app.showRace(type1, type2, laps));
        Button menu = new Button("Back to Menu");
        menu.setOnAction(e -> app.showMenu());

        VBox popup = new VBox(15, message, restart, menu);
        popup.setAlignment(Pos.CENTER);
        popup.setMaxSize(300, 200);
        popup.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        root.getChildren().add(popup);
    }
private void draw() {
        drawTrack();

        for (TrackObject o : race.getTrack().getObjects()) {
            double r = o.getRadius();
            gc.setFill(Color.web(o.getColorCode()));
            gc.fillOval(o.getX() - r, o.getY() - r, r * 2, r * 2);
            gc.setFill(Color.GRAY);
            gc.fillText(o.getLabel(), o.getX(), o.getY() - 11);
        }

        drawVehicle(race.getPlayer1(), Color.CRIMSON, "P1");
        drawVehicle(race.getPlayer2(), Color.DODGERBLUE, "P2");
        drawHud(race.getPlayer1(), "Player 1", 10);
        drawHud(race.getPlayer2(), "Player 2", Track.WIDTH - 200);

        gc.setFill(Color.WHITE);
        gc.fillText(String.format("Time: %.1f", race.getTime()), Track.CENTER_X, 30);
        if (race.getCountdownText() != null) {
            gc.fillText(race.getCountdownText(), Track.CENTER_X, Track.CENTER_Y - 90);
        }
    }
    

    private void drawTrack() {
        gc.setFill(Color.web("#287447"));
        gc.fillRect(0, 0, Track.WIDTH, Track.HEIGHT);
        oval(Color.web("#45494c"), Track.OUTER_RX, Track.OUTER_RY);
        oval(Color.web("#287447"), Track.INNER_RX, Track.INNER_RY);

        double top = Track.CENTER_Y - Track.OUTER_RY;
        double height = Track.OUTER_RY - Track.INNER_RY;
        for (int i = 0; i * 11.5 < height; i++) {
            for (int j = 0; j < 2; j++) {
                gc.setFill((i + j) % 2 == 0 ? Color.WHITE : Color.BLACK);
                gc.fillRect(Track.CENTER_X - 8 + j

* 8, top + i * 11.5, 8, 11.5);
            }
        }

        if (showCheckpoints) {
            gc.setFill(Color.rgb(255, 0, 255, 0.5));
            for (Checkpoint c : race.getTrack().getCheckpoints()) {
                gc.fillRect(c.x(), c.y(), c.width(), c.height());
            }
        }
    }

    private void oval(Color color, double rx, double ry) {
        gc.setFill(color);
        gc.fillOval(Track.CENTER_X - rx, Track.CENTER_Y - ry, rx * 2, ry * 2);
    }

    private void drawVehicle(Vehicle v, Color color, String tag) {
        double length = 34;
        double width = 18;
        if (v.getTypeName().equals("Truck")) {
            length = 44;
            width = 22;
        } else if (v.getTypeName().equals("Bike")) {
            length = 28;
            width = 9;
        }
        gc.save();
        gc.translate(v.getX(), v.getY());
        gc.rotate(Math.toDegrees(v.getAngle()));
        if (v.isBoosted()) {
            gc.setFill(Color.ORANGE);
            gc.fillOval(-length / 2 - 12, -5, 14, 10);
        }
        gc.setFill(color);
        gc.fillRoundRect(-length / 2, -width / 2, length, width, 8, 8);
        gc.setFill(Color.LIGHTBLUE);
        gc.fillRect(length / 2 - 10, -width / 2 + 2, 6, width - 4);
        gc.restore();

        text(tag, v.getX(), v.getY() - 20, 12, Color.WHITE);
    }

    private void drawHud(Vehicle v, String player, double x) {
        gc.setFill(Color.rgb(0, 0, 0, 0.65));
        gc.fillRoundRect(x, 8, 190, 78, 12, 12);

        int lap = Math.min(v.getLaps() + 1, race.getTotalLaps());
        double middle = x + 95;
        text(player + ": " + v.getTypeName(), middle, 22, 14, Color.WHITE);
        text("Lap " + lap + "/" + race.getTotalLaps(), middle, 42, 14, Color.WHITE);
        text("Speed: " + (int) Math.abs(v.getSpeed()), middle, 60, 14, Color.WHITE);

        double ratio = Math.min(1, Math.abs(v.getSpeed()) / (v.getMaxSpeed() * 1.4));
        gc.setFill(Color.LIMEGREEN);
        gc.fillRect(x + 15, 73, 160 * ratio, 6);
    }

    private void text(String value, double x, double y, double size, Color color) {
        gc.setFill(color);
        gc.setFont(Font.font("Arial", size));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(value, x, y);
    }
}
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        
    }
    
}

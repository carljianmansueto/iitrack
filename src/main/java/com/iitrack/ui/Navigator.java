package com.iitrack.ui;

import com.iitrack.structures.ArrayStack;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/** Switches screens by swapping the Scene root. Name = FXML file without ".fxml". Remembers history for Back. */
public final class Navigator {
    private static Stage stage;
    public static String current = "";
    private static final ArrayStack<String> history = new ArrayStack<>();

    private Navigator() {}

    public static void init(Stage s) {
        stage = s;
    }

    public static void goTo(String name) {
        show(name, true);
    }

    /** Returns to the previous screen (Home if there is none). */
    public static void back() {
        show(history.isEmpty() ? "home" : history.pop(), false);
    }

    public static void clearHistory() {
        history.clear();
    }

    private static void show(String name, boolean remember) {
        URL url = Navigator.class.getResource("/iitrack/" + name + ".fxml");
        if (url == null) {
            new Alert(Alert.AlertType.INFORMATION, "The \"" + name + "\" screen isn't built yet.").show();
            return;
        }
        String previous = current;
        current = name; // set before loading so the navbar highlights the right tab
        try {
            Parent root = FXMLLoader.load(url);
            if (remember && !previous.isEmpty() && !previous.equals(name)) history.push(previous);
            if (stage.getScene() == null) {
                Scene scene = new Scene(new ZoomPane(root), 1100, 720);
                scene.getStylesheets().add(Navigator.class.getResource("/iitrack/styles.css").toExternalForm());
                scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> { // Ctrl + / Ctrl - / Ctrl 0 to zoom
                    if (!e.isControlDown()) return;
                    KeyCode k = e.getCode();
                    if (k == KeyCode.EQUALS || k == KeyCode.PLUS || k == KeyCode.ADD) ZoomPane.zoomBy(1.1);
                    else if (k == KeyCode.MINUS || k == KeyCode.SUBTRACT) ZoomPane.zoomBy(1 / 1.1);
                    else if (k == KeyCode.DIGIT0 || k == KeyCode.NUMPAD0) ZoomPane.resetZoom();
                    else return;
                    scene.getRoot().requestLayout();
                    e.consume();
                });
                stage.setScene(scene);
            } else {
                stage.getScene().setRoot(new ZoomPane(root));
            }
        } catch (IOException | RuntimeException e) {
            current = previous;
            e.printStackTrace();
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            new Alert(Alert.AlertType.ERROR, "Couldn't open the \"" + name + "\" screen:\n" + root).show();
        }
    }
}

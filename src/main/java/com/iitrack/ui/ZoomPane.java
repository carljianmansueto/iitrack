package com.iitrack.ui;

import javafx.scene.Parent;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;

/**
 * Wraps a screen so the whole UI zooms with the window.
 * The screen is designed for about 1100x700; bigger windows scale everything up, smaller ones scale it down.
 */
public class ZoomPane extends Pane {
    private static final double BASE_W = 1100, BASE_H = 700;
    private static final double MIN_ZOOM = 0.6, MAX_ZOOM = 2.5;

    /** Extra zoom chosen by the user with Ctrl + / Ctrl - / Ctrl 0. */
    private static double userZoom = 1.0;

    public static void zoomBy(double factor) { userZoom = Math.max(0.6, Math.min(2.0, userZoom * factor)); }
    public static void resetZoom() { userZoom = 1.0; }

    private final Parent content;
    private final Scale scale = new Scale(1, 1, 0, 0);

    public ZoomPane(Parent content) {
        this.content = content;
        content.getTransforms().add(scale);
        getChildren().add(content);
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth(), h = getHeight();
        double s = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, Math.min(w / BASE_W, h / BASE_H) * userZoom));
        scale.setX(s);
        scale.setY(s);
        content.resizeRelocate(0, 0, w / s, h / s); // fill the window exactly after scaling
    }
}

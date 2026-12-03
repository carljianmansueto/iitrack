package com.iitrack.ui;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

/** Password field with a Show/Hide button. Use in FXML like a normal control. */
public class PasswordInput extends HBox {
    private final PasswordField hidden = new PasswordField();
    private final TextField shown = new TextField();
    private final Button toggle = new Button("Show");

    public PasswordInput() {
        shown.textProperty().bindBidirectional(hidden.textProperty());
        shown.setVisible(false);
        shown.setManaged(false);
        StackPane field = new StackPane(hidden, shown);
        HBox.setHgrow(field, Priority.ALWAYS);

        toggle.getStyleClass().add("show-btn");
        toggle.setFocusTraversable(false);
        toggle.setOnAction(e -> {
            boolean show = !shown.isVisible();
            shown.setVisible(show);
            shown.setManaged(show);
            hidden.setVisible(!show);
            hidden.setManaged(!show);
            toggle.setText(show ? "Hide" : "Show");
            (show ? shown : hidden).requestFocus();
        });

        setSpacing(6);
        setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(field, toggle);
    }

    public String getText() { return hidden.getText(); }
    public void setText(String t) { hidden.setText(t); }
    public void clear() { hidden.clear(); }
    public String getPromptText() { return hidden.getPromptText(); }
    public void setPromptText(String t) { hidden.setPromptText(t); shown.setPromptText(t); }

    // Full JavaFX property so FXML's onAction="#method" attribute loads correctly
    private final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>();

    {
        onAction.addListener((o, a, h) -> {
            hidden.setOnAction(h);
            shown.setOnAction(h);
        });
    }

    public ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public void setOnAction(EventHandler<ActionEvent> h) { onAction.set(h); }
}

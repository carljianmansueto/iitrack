package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Conversation;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class ChatController {
    @FXML private VBox conversationList;
    @FXML private VBox messagesBox;
    @FXML private Label headerLabel;
    @FXML private TextField inputField;
    @FXML private ScrollPane messageScroll;
    @FXML private VBox composer;

    private static ChatController live; // the chat screen currently on display

    @FXML
    private void initialize() {
        live = this;
        refreshList();
        showActive();
    }

    private void refreshList() {
        conversationList.getChildren().clear();
        if (Store.conversations.isEmpty()) {
            Label empty = new Label("No messages yet.");
            empty.getStyleClass().add("small-text");
            conversationList.getChildren().add(empty);
            return;
        }
        for (Conversation c : Store.conversations) {
            Button b = new Button(c.title + "\n" + c.with);
            b.getStyleClass().add("conv-item");
            if (c == Store.activeConversation) b.getStyleClass().add("conv-item-active");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> { Store.activeConversation = c; refreshList(); showActive(); });
            conversationList.getChildren().add(b);
        }
    }

    private void showActive() {
        messagesBox.getChildren().clear();
        Conversation c = Store.activeConversation;
        if (c == null) {
            headerLabel.setText("Choose a conversation");
            composer.setDisable(true);
            return;
        }
        composer.setDisable(false);
        headerLabel.setText(c.title + " · " + c.with);
        if (c.messages.isEmpty()) {
            Label hi = new Label("Say hello 👋");
            hi.getStyleClass().add("small-text");
            messagesBox.getChildren().add(hi);
        }
        for (Conversation.Message m : c.messages) {
            Label bubble = new Label(m.text());
            bubble.setWrapText(true);
            bubble.setMaxWidth(380);
            bubble.getStyleClass().add(m.mine() ? "bubble-mine" : "bubble-theirs");
            HBox row = new HBox(bubble);
            row.setAlignment(m.mine() ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            messagesBox.getChildren().add(row);
        }
        Platform.runLater(() -> messageScroll.setVvalue(1.0));
    }

    @FXML
    private void onSend() {
        String text = inputField.getText() == null ? "" : inputField.getText().trim();
        if (text.isEmpty() || Store.activeConversation == null) return;
        Conversation c = Store.activeConversation;
        Store.addMessage(c, true, text);
        inputField.clear();
        showActive();

        // Demo reply: there is no second user yet, so a canned answer arrives after a moment.
        PauseTransition wait = new PauseTransition(Duration.seconds(1.2));
        wait.setOnFinished(e -> {
            Store.addMessage(c, false, demoReply(text));
            if (live == this && Store.activeConversation == c) showActive();
        });
        wait.play();
    }

    private static String demoReply(String text) {
        String t = text.toLowerCase();
        if (t.contains("available")) return "Yes, it's still with me. Can you tell me a bit about it first?";
        if (t.contains("mine")) return "Okay! What's one detail only the owner would know?";
        if (t.contains("meet")) return "How about the library entrance at 3 PM? Please bring your school ID.";
        return "Thanks for the message! I'll get back to you soon.";
    }

    @FXML
    private void onChip(ActionEvent e) {
        inputField.setText(((Button) e.getSource()).getText());
        onSend();
    }
}

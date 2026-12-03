package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;
import com.iitrack.service.Auth;
import com.iitrack.service.Session;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ProfileController {
    @FXML private Label avatar, nameLabel, emailLabel, joinedLabel, msgLabel;
    @FXML private Label reportsLabel, returnedLabel, claimsLabel;
    @FXML private TextField nameField;
    @FXML private PasswordInput passwordField;

    @FXML
    private void initialize() {
        nameField.setText(Session.displayName);
        refresh();
    }

    private void refresh() {
        String n = Session.displayName.isBlank() ? "?" : Session.displayName;
        avatar.setText(n.substring(0, 1).toUpperCase());
        nameLabel.setText(Session.displayName);
        emailLabel.setText(Session.email);
        joinedLabel.setText("Joined " + Session.joined.format(CardFactory.FMT));
        var mine = Store.mine();
        reportsLabel.setText(String.valueOf(mine.size()));
        returnedLabel.setText(String.valueOf(mine.stream().filter(i -> i.status == Item.Status.RETURNED).count()));
        claimsLabel.setText(String.valueOf(Session.claims));
    }

    @FXML
    private void onSave() {
        String pw = passwordField.getText();
        if (nameField.getText().isBlank()) { msgLabel.setText("Display name can't be empty."); return; }
        if (!pw.isEmpty() && !pw.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")) {
            msgLabel.setText("Password: 8+ characters, a letter and a number.");
            return;
        }
        Auth.updateProfile(nameField.getText().trim(), pw);
        passwordField.clear();
        msgLabel.setText("Saved.");
        refresh();
    }

    @FXML
    private void onReset() {
        Store.reset();
        Session.claims = 0;
        msgLabel.setText("Demo data reset.");
        refresh();
    }

    @FXML
    private void onDelete() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete your account and your reports?",
            ButtonType.OK, ButtonType.CANCEL);
        a.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
            Auth.deleteAccount();
            Navigator.clearHistory();
            Navigator.goTo("landing");
        });
    }
}

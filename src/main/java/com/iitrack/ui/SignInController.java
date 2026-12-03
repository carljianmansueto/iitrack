package com.iitrack.ui;

import com.iitrack.service.Auth;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SignInController {
    private static final int MAX_TRIES = 5;
    private static final long COOLDOWN_MS = 30_000;
    private static int failures;
    private static long lockedUntil;

    @FXML private TextField emailField;
    @FXML private PasswordInput passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void onSignIn() {
        long now = System.currentTimeMillis();
        if (now < lockedUntil) {
            errorLabel.setText("Too many tries. Wait " + ((lockedUntil - now) / 1000 + 1) + "s and try again.");
            return;
        }
        if (Auth.login(emailField.getText(), passwordField.getText())) {
            failures = 0;
            Navigator.goTo("home");
            return;
        }
        failures++;
        if (failures >= MAX_TRIES) {
            failures = 0;
            lockedUntil = now + COOLDOWN_MS;
            errorLabel.setText("Too many tries. Try again in 30 seconds.");
        } else {
            errorLabel.setText("No match. " + (MAX_TRIES - failures) + " tries before a short cooldown.");
        }
    }

    @FXML private void onCreateAccount() { Navigator.goTo("signup"); }
}

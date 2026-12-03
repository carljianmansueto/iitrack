package com.iitrack.ui;

import com.iitrack.service.Auth;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class SignUpController {
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordInput passwordField;
    @FXML private PasswordInput confirmField;
    @FXML private Label errorLabel;

    @FXML
    private void onJoin() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String pw = passwordField.getText();
        if (name.isEmpty()) { errorLabel.setText("Please enter your name."); return; }
        if (!email.endsWith("@g.msuiit.edu.ph")) { errorLabel.setText("Only @g.msuiit.edu.ph accounts are accepted."); return; }
        if (!pw.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")) { errorLabel.setText("Password: 8+ characters, a letter and a number."); return; }
        if (!pw.equals(confirmField.getText())) { errorLabel.setText("Passwords don't match."); return; }
        String err = Auth.register(name, email, pw);
        if (err != null) { errorLabel.setText(err); return; }
        Navigator.goTo("home");
    }

    @FXML private void onSignIn() { Navigator.goTo("signin"); }
}

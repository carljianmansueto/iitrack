package com.iitrack.ui;

import com.iitrack.service.Auth;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class NavbarController {
    @FXML private HBox links;

    @FXML
    private void initialize() {
        for (Node n : links.getChildren()) {
            if (n instanceof Button b && Navigator.current.equals(b.getUserData())) {
                b.getStyleClass().add("nav-link-active");
            }
        }
    }

    @FXML
    private void go(ActionEvent e) {
        Navigator.goTo((String) ((Node) e.getSource()).getUserData());
    }

    @FXML private void onSignOut() {
        Auth.logout();
        Navigator.clearHistory();
        Navigator.goTo("signin");
    }
}

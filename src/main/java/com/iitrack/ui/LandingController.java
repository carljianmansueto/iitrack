package com.iitrack.ui;

import javafx.fxml.FXML;

public class LandingController {
    @FXML private void onCreate() { Navigator.goTo("signup"); }
    @FXML private void onSignIn() { Navigator.goTo("signin"); }
}

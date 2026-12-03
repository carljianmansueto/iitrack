package com.iitrack;

import com.iitrack.data.Database;
import com.iitrack.data.Store;
import com.iitrack.ui.Navigator;

import javafx.application.Application;
import javafx.stage.Stage;

public class IITrackApplication extends Application {
    @Override
    public void start(Stage stage) {
        Database.init();
        Store.init();
        Navigator.init(stage);
        stage.setTitle("IITrack — Lost it? Track it.");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        Navigator.goTo("landing");
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

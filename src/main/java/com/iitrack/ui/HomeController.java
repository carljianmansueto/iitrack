package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;
import com.iitrack.service.Session;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.Comparator;

public class HomeController {
    @FXML private Label greeting;
    @FXML private TextField quickField;
    @FXML private ComboBox<String> typeBox;
    @FXML private ComboBox<String> categoryBox;
    @FXML private FlowPane cards;
    @FXML private Label reunitedLabel, waitingLabel, totalLabel;

    @FXML
    private void initialize() {
        greeting.setText("Hey " + Session.firstName() + ", lost anything lately?");
        typeBox.getItems().setAll("All clues", "Lost", "Found");
        typeBox.getSelectionModel().selectFirst();
        categoryBox.getItems().add("Everything");
        categoryBox.getItems().addAll(Store.CATEGORIES);
        categoryBox.getSelectionModel().selectFirst();
        refresh();
    }

    private void refresh() {
        cards.getChildren().clear();
        Store.items.stream()
            .sorted(Comparator.comparing((Item i) -> i.date).reversed())
            .limit(3)
            .forEach(i -> cards.getChildren().add(CardFactory.build(i, this::refresh)));
        long returned = Store.items.stream().filter(i -> i.status == Item.Status.RETURNED).count();
        long waiting = Store.items.stream().filter(i -> i.status == Item.Status.OPEN).count();
        reunitedLabel.setText(String.valueOf(returned));
        waitingLabel.setText(String.valueOf(waiting));
        totalLabel.setText(String.valueOf(Store.items.size()));
    }

    @FXML private void onLost() { ReportController.startNew("LOST"); }
    @FXML private void onFound() { ReportController.startNew("FOUND"); }

    @FXML
    private void onSeeAll() {
        Store.pendingKeyword = quickField.getText() == null ? "" : quickField.getText().trim();
        Navigator.goTo("search");
    }
}

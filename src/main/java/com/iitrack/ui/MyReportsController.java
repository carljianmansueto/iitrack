package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;

import java.util.List;

public class MyReportsController {
    @FXML private ToggleGroup filterGroup;
    @FXML private FlowPane cards;
    @FXML private Label emptyLabel;

    @FXML
    private void initialize() {
        filterGroup.selectedToggleProperty().addListener((o, a, b) -> {
            if (b == null) a.setSelected(true); // keep one selected
            else refresh();
        });
        refresh();
    }

    private void refresh() {
        Toggle t = filterGroup.getSelectedToggle();
        String f = t == null ? "all" : (String) t.getUserData();
        List<Item> list = Store.mine().stream().filter(i -> switch (f) {
            case "lost" -> i.type.equals("LOST");
            case "found" -> i.type.equals("FOUND");
            case "returned" -> i.status == Item.Status.RETURNED;
            default -> true;
        }).toList();
        cards.getChildren().clear();
        for (Item i : list) cards.getChildren().add(CardFactory.build(i, this::refresh));
        emptyLabel.setVisible(list.isEmpty());
        emptyLabel.setManaged(list.isEmpty());
    }

    @FXML
    private void onNew() {
        ButtonType lost = new ButtonType("I lost something");
        ButtonType found = new ButtonType("I found something");
        Alert a = new Alert(Alert.AlertType.NONE, "What would you like to report?", lost, found, ButtonType.CANCEL);
        a.setTitle("New report");
        a.showAndWait().ifPresent(b -> {
            if (b == lost) ReportController.startNew("LOST");
            else if (b == found) ReportController.startNew("FOUND");
        });
    }
}

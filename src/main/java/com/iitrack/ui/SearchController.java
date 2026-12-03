package com.iitrack.ui;

import com.iitrack.algorithms.BubbleSort;
import com.iitrack.algorithms.KeywordSearch;

import com.iitrack.data.Store;
import com.iitrack.model.Item;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SearchController {
    @FXML private TextField keywordField;
    @FXML private ComboBox<String> typeBox, categoryBox, locationBox, statusBox, sortBox;
    @FXML private DatePicker fromDate, toDate;
    @FXML private CheckBox bubbleBox;
    @FXML private Label resultsLabel;
    @FXML private FlowPane results;

    @FXML
    private void initialize() {
        typeBox.getItems().setAll("All", "Lost", "Found");
        categoryBox.getItems().add("All");
        categoryBox.getItems().addAll(Store.CATEGORIES);
        locationBox.getItems().add("Anywhere");
        locationBox.getItems().addAll(Store.locations());
        statusBox.getItems().setAll("Any", "Open", "Claimed", "Returned");
        sortBox.getItems().setAll("Newest", "Oldest", "A–Z");
        resetFilters();
        keywordField.setText(Store.pendingKeyword);
        Store.pendingKeyword = "";

        keywordField.textProperty().addListener((o, a, b) -> refresh());
        for (ComboBox<String> c : List.of(typeBox, categoryBox, locationBox, statusBox, sortBox)) {
            c.valueProperty().addListener((o, a, b) -> refresh());
        }
        bubbleBox.selectedProperty().addListener((o, a, b) -> refresh());
        fromDate.valueProperty().addListener((o, a, b) -> refresh());
        toDate.valueProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    private void resetFilters() {
        keywordField.clear();
        typeBox.setValue("All");
        categoryBox.setValue("All");
        locationBox.setValue("Anywhere");
        statusBox.setValue("Any");
        sortBox.setValue("Newest");
        fromDate.setValue(null);
        toDate.setValue(null);
    }

    @FXML
    private void onClear() {
        resetFilters();
        refresh();
    }

    private void refresh() {
        List<Item> list = new ArrayList<>();
        for (Item i : Store.items) {
            if (!KeywordSearch.matches(i, keywordField.getText())) continue;
            if (!"All".equals(typeBox.getValue()) && !i.type.equalsIgnoreCase(typeBox.getValue())) continue;
            if (!"All".equals(categoryBox.getValue()) && !i.category.equals(categoryBox.getValue())) continue;
            if (!"Anywhere".equals(locationBox.getValue()) && !i.location.equals(locationBox.getValue())) continue;
            if (!"Any".equals(statusBox.getValue()) && !i.status.label.equals(statusBox.getValue())) continue;
            if (fromDate.getValue() != null && i.date.isBefore(fromDate.getValue())) continue;
            if (toDate.getValue() != null && i.date.isAfter(toDate.getValue())) continue;
            list.add(i);
        }
        Comparator<Item> cmp = switch (sortBox.getValue() == null ? "Newest" : sortBox.getValue()) {
            case "Oldest" -> Comparator.comparing((Item i) -> i.date);
            case "A–Z" -> Comparator.comparing((Item i) -> i.title.toLowerCase());
            default -> Comparator.comparing((Item i) -> i.date).reversed();
        };
        if (bubbleBox.isSelected()) BubbleSort.sort(list, cmp); // the course algorithm
        else list.sort(cmp);
        resultsLabel.setText("Found " + list.size() + (list.size() == 1 ? " match" : " matches"));
        results.getChildren().clear();
        for (Item i : list) results.getChildren().add(CardFactory.build(i, this::refresh));
    }
}

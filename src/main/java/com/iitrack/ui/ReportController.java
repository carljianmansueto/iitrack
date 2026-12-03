package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;
import com.iitrack.service.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/** The "Report something lost / found" page (also used to edit a report). */
public class ReportController {
    private static String newType = "LOST";
    private static Item editing;

    public static void startNew(String type) {
        newType = type;
        editing = null;
        Navigator.goTo("report");
    }

    public static void startEdit(Item item) {
        editing = item;
        Navigator.goTo("report");
    }

    @FXML private Label tagLabel, titleLabel, errorLabel, photoName;
    @FXML private TextField nameField, keptField;
    @FXML private ComboBox<String> categoryBox, locationBox, contactBox;
    @FXML private TextArea detailsArea;
    @FXML private DatePicker dateBox;

    private File photo;
    private String type;

    @FXML
    private void initialize() {
        type = editing != null ? editing.type : newType;
        boolean lost = type.equals("LOST");
        tagLabel.setText(lost ? "Where did it wander off?" : "Nice find, campus hero!");
        titleLabel.setText(editing != null ? "Edit your report" : lost ? "Report something lost" : "Report something found");

        categoryBox.getItems().addAll(Store.CATEGORIES);
        locationBox.getItems().addAll(Store.landmarks());
        contactBox.getItems().addAll("In-app chat only", "In-app chat or campus office");
        contactBox.setValue(contactBox.getItems().get(0));
        dateBox.setValue(LocalDate.now());

        if (editing != null) {
            nameField.setText(editing.title);
            categoryBox.setValue(editing.category);
            detailsArea.setText(editing.description);
            locationBox.setValue(editing.location);
            dateBox.setValue(editing.date);
            keptField.setText(editing.keptAt == null ? "" : editing.keptAt);
            if (editing.contact != null) contactBox.setValue(editing.contact);
            if (editing.photoUri != null) photoName.setText("Current photo kept");
        }
    }

    @FXML
    private void onChoosePhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose a photo");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File f = fc.showOpenDialog(nameField.getScene().getWindow());
        if (f != null) {
            photo = f;
            photoName.setText(f.getName());
        }
    }

    @FXML
    private void onSave() {
        if (nameField.getText().isBlank()) { errorLabel.setText("Please add an item name."); return; }
        if (categoryBox.getValue() == null) { errorLabel.setText("Please choose a category."); return; }
        if (locationBox.getValue() == null) { errorLabel.setText("Please pick a landmark."); return; }

        String kept = keptField.getText() == null ? "" : keptField.getText().trim();
        LocalDate when = dateBox.getValue() == null ? LocalDate.now() : dateBox.getValue();

        if (editing == null) {
            Item it = new Item(nameField.getText().trim(), type, categoryBox.getValue(), locationBox.getValue(),
                when, detailsArea.getText().trim(), Session.email);
            it.keptAt = kept.isEmpty() ? null : kept;
            it.contact = contactBox.getValue();
            if (photo != null) it.photoUri = savePhoto(photo);
            Store.add(it);
        } else {
            editing.title = nameField.getText().trim();
            editing.category = categoryBox.getValue();
            editing.location = locationBox.getValue();
            editing.date = when;
            editing.description = detailsArea.getText().trim();
            editing.keptAt = kept.isEmpty() ? null : kept;
            editing.contact = contactBox.getValue();
            if (photo != null) {
                String uri = savePhoto(photo);
                if (uri != null) editing.photoUri = uri;
            }
            Store.update(editing);
            editing = null;
        }
        Navigator.back();
    }

    @FXML
    private void onCancel() {
        editing = null;
        Navigator.back();
    }

    /** Copies the photo into ~/.iitrack/photos so it still exists if the original is moved. */
    private static String savePhoto(File src) {
        try {
            Path dir = Path.of(System.getProperty("user.home"), ".iitrack", "photos");
            Files.createDirectories(dir);
            Path dest = dir.resolve(System.currentTimeMillis() + "-" + src.getName());
            Files.copy(src.toPath(), dest);
            return dest.toUri().toString();
        } catch (IOException e) {
            new Alert(Alert.AlertType.WARNING, "Couldn't save the photo, so the report was saved without it.").show();
            return null;
        }
    }
}

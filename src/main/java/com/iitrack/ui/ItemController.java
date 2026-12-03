package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;
import com.iitrack.service.Auth;
import com.iitrack.service.Session;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

public class ItemController {
    private static final double PHOTO_W = 480, PHOTO_H = 380;

    @FXML private StackPane photoPanel;
    @FXML private Label typeTag, titleLabel, descLabel;
    @FXML private Label categoryVal, statusVal, locationVal, dateVal, reporterVal, keptVal, claimBox;
    @FXML private FlowPane actions;

    private Item it;

    @FXML
    private void initialize() {
        it = Store.selectedItem;
        if (it == null) {
            Platform.runLater(() -> Navigator.goTo("home"));
            return;
        }
        refresh();
    }

    private void refresh() {
        // Photo: shown whole (not cropped) — scaled to fit inside the panel
        photoPanel.getChildren().clear();
        String imageUrl = it.imageUrl();
        if (imageUrl != null) {
            ImageView iv = new ImageView(new Image(imageUrl, PHOTO_W * 2, PHOTO_H * 2, true, true, true));
            iv.setPreserveRatio(true);
            iv.setFitWidth(PHOTO_W - 8);
            iv.setFitHeight(PHOTO_H - 8);
            photoPanel.getChildren().add(iv);
        } else {
            Label icon = new Label(CardFactory.emoji(it.category));
            icon.setStyle("-fx-font-size: 96px;");
            photoPanel.getChildren().add(icon);
        }

        boolean mine = it.owner.equals(Session.email);
        typeTag.setText(it.type);
        typeTag.getStyleClass().removeAll("tag-lost", "tag-found");
        typeTag.getStyleClass().add(it.type.equals("LOST") ? "tag-lost" : "tag-found");
        titleLabel.setText(it.title);
        descLabel.setText(it.description);
        categoryVal.setText(it.category);
        statusVal.setText(it.status.label);
        locationVal.setText(it.location);
        dateVal.setText(it.date.format(CardFactory.FMT));
        reporterVal.setText(mine ? Session.displayName : Auth.nameFor(it.owner));
        keptVal.setText(it.keptAt != null && !it.keptAt.isBlank() ? it.keptAt
            : it.type.equals("FOUND") ? (mine ? "Mine" : "With the finder") : "—");
        claimBox.setText("Claim line: " + it.claimLine + (it.claimLine == 1 ? " person" : " people"));

        actions.getChildren().clear();
        if (mine) {
            Button edit = new Button("Edit");
            edit.getStyleClass().add("btn-secondary");
            edit.setOnAction(e -> ReportController.startEdit(it));
            actions.getChildren().add(edit);
            if (it.status != Item.Status.RETURNED) {
                Button done = new Button("Mark as Returned");
                done.getStyleClass().add("btn-secondary");
                done.setOnAction(e -> { it.status = Item.Status.RETURNED; Store.save(it); refresh(); });
                actions.getChildren().add(done);
            }
            Button del = new Button("Delete");
            del.getStyleClass().add("btn-danger");
            del.setOnAction(e -> {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete \"" + it.title + "\"?", ButtonType.OK, ButtonType.CANCEL);
                a.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
                    Store.delete(it);
                    Store.selectedItem = null;
                    Navigator.back();
                });
            });
            actions.getChildren().add(del);
        } else {
            Button msg = new Button("Message owner");
            msg.getStyleClass().add("btn-yellow");
            msg.setOnAction(e -> { Store.openConversation(it); Navigator.goTo("chat"); });
            actions.getChildren().add(msg);
            if (it.type.equals("FOUND") && it.status == Item.Status.OPEN) {
                Button claim = new Button("Claim this");
                claim.getStyleClass().add("btn-primary");
                claim.setOnAction(e -> {
                    Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Join the claim line for \"" + it.title + "\"?",
                        ButtonType.OK, ButtonType.CANCEL);
                    a.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
                        it.claimLine++;
                        Store.save(it);
                        Auth.addClaim();
                        refresh();
                    });
                });
                actions.getChildren().add(claim);
            }
        }
    }

    @FXML private void onBack() { Navigator.back(); }
}

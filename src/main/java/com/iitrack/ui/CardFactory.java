package com.iitrack.ui;

import com.iitrack.data.Store;
import com.iitrack.model.Item;
import com.iitrack.service.Auth;
import com.iitrack.service.Session;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

/** Builds the polaroid-style item card used on Home, Search and My Reports. */
public final class CardFactory {
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private CardFactory() {}

    public static String emoji(String category) {
        return switch (category) {
            case "Bottles" -> "🥤";
            case "IDs" -> "🪪";
            case "Wallets" -> "👛";
            case "Gadgets" -> "🎧";
            case "Bags" -> "🎒";
            case "Keys" -> "🔑";
            case "Clothing" -> "🧥";
            case "Books" -> "📚";
            case "Stationery" -> "📏";
            case "Accessories" -> "☂";
            default -> "📦";
        };
    }

    public static VBox build(Item it, Runnable onChange) {
        StackPane photo;
        String imageUrl = it.imageUrl();
        if (imageUrl != null) {
            ImageView iv = new ImageView(new Image(imageUrl, 436, 328, true, true, true));
            iv.setFitWidth(218);
            iv.setFitHeight(164);
            iv.setPreserveRatio(true);
            photo = new StackPane(iv);
        } else {
            Label icon = new Label(emoji(it.category));
            icon.setStyle("-fx-font-size: 40px;");
            photo = new StackPane(icon);
        }
        photo.getStyleClass().add("card-photo");
        photo.setMinHeight(imageUrl != null ? 170 : 110);
        photo.setPrefHeight(imageUrl != null ? 170 : 110);

        Label title = new Label(it.title);
        title.getStyleClass().add("card-title");
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);
        Label tag = new Label(it.type);
        tag.getStyleClass().add(it.type.equals("LOST") ? "tag-lost" : "tag-found");
        HBox top = new HBox(8, title, tag);
        top.setAlignment(Pos.TOP_LEFT);

        Label meta = new Label("• " + it.location + " · " + it.date.format(FMT));
        meta.getStyleClass().add("small-text");
        meta.setWrapText(true);

        Label status = new Label(it.status.label);
        status.getStyleClass().addAll("status-chip", "status-" + it.status.name().toLowerCase());
        Label claims = new Label("Claim line: " + it.claimLine);
        claims.getStyleClass().add("small-text");
        HBox statusRow = new HBox(8, status, claims);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        Label desc = new Label(it.description);
        desc.getStyleClass().add("small-text");
        desc.setWrapText(true);

        Button view = new Button("View");
        view.getStyleClass().add("btn-secondary");
        view.setOnAction(e -> { Store.selectedItem = it; Navigator.goTo("item"); });

        FlowPane actions = new FlowPane(8, 8, view);
        boolean mine = it.owner.equals(Session.email);
        if (mine) {
            if (it.status != Item.Status.RETURNED) {
                Button done = new Button("Mark returned");
                done.getStyleClass().add("btn-yellow");
                done.setOnAction(e -> { it.status = Item.Status.RETURNED; Store.save(it); onChange.run(); });
                actions.getChildren().add(done);
            }
        } else {
            Button msg = new Button("Message");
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
                        onChange.run();
                    });
                });
                actions.getChildren().add(claim);
            }
        }

        VBox card = new VBox(8, photo, top, meta, statusRow, desc, actions);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(12));
        card.setPrefWidth(250);
        card.setMinWidth(250);
        card.setMaxWidth(250);
        return card;
    }
}

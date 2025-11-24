package com.view2gather;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class buildContainers {

    VideoChatController controller;

    public buildContainers(VideoChatController controller) {
        this.controller = controller;
    }

    public VBox createChatMessageReceived(String user, String message) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER_RIGHT);
        root.setNodeOrientation(javafx.geometry.NodeOrientation.RIGHT_TO_LEFT);

        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_RIGHT);
        hbox.setPrefSize(200.0, 42.0);
        VBox.setVgrow(hbox, javafx.scene.layout.Priority.ALWAYS);

        String imagePath = "images/icons/detailed/user.png";
        Image newImage = new Image(getClass().getResourceAsStream(imagePath));
        ImageView imageView = new ImageView();
        imageView.setImage(newImage);
        imageView.setFitHeight(24.0);
        imageView.setFitWidth(18.0);
        imageView.setPreserveRatio(true);

        Label nameLabel = new Label(user);
        nameLabel.setAlignment(Pos.CENTER_RIGHT);
        nameLabel.setTextFill(javafx.scene.paint.Color.WHITE);
        nameLabel.setFont(Font.font("System Bold", FontWeight.BOLD, 16.0));
        nameLabel.setWrapText(true);
        HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);
        HBox.setMargin(nameLabel, new Insets(0, 0, 0, 2));

        Pane avatarConfigPane = new Pane();
        avatarConfigPane.setPrefSize(35.0, 35.0);
        avatarConfigPane.setMaxSize(35.0, 35.0);
        avatarConfigPane.getStyleClass().add("avatar-config");
        HBox.setMargin(avatarConfigPane, new Insets(0, 0, 0, 5));

        hbox.getChildren().addAll(imageView, nameLabel, avatarConfigPane);

        VBox messageVBox = new VBox();
        messageVBox.setAlignment(Pos.TOP_RIGHT);

        Label messageLabel = new Label(message);
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("align-right");
        VBox.setVgrow(messageLabel, javafx.scene.layout.Priority.ALWAYS);
        VBox.setMargin(messageLabel, new Insets(5, 0, 10, 0));

        messageVBox.getChildren().add(messageLabel);

        root.getChildren().addAll(hbox, messageVBox);

        return root;
    }

    public VBox createChatMessageSended(String user, String message) {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER_RIGHT);
        root.setNodeOrientation(javafx.geometry.NodeOrientation.LEFT_TO_RIGHT);

        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_RIGHT);
        hbox.setPrefSize(200.0, 42.0);
        VBox.setVgrow(hbox, javafx.scene.layout.Priority.ALWAYS);

        String imagePath = "images/icons/detailed/user.png";
        Image newImage = new Image(getClass().getResourceAsStream(imagePath));
        ImageView imageView = new ImageView();
        imageView.setImage(newImage);
        imageView.setFitHeight(24.0);
        imageView.setFitWidth(18.0);
        imageView.setPreserveRatio(true);

        Label nameLabel = new Label(user);
        nameLabel.setAlignment(Pos.CENTER_RIGHT);
        nameLabel.setTextFill(javafx.scene.paint.Color.WHITE);
        nameLabel.setFont(Font.font("System Bold", FontWeight.BOLD, 16.0));
        nameLabel.setWrapText(true);
        HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);
        HBox.setMargin(nameLabel, new Insets(0, 0, 0, 2));

        Pane avatarConfigPane = new Pane();
        avatarConfigPane.setPrefSize(35.0, 35.0);
        avatarConfigPane.setMaxSize(35.0, 35.0);
        avatarConfigPane.getStyleClass().add("avatar-config");
        HBox.setMargin(avatarConfigPane, new Insets(0, 0, 0, 5));

        hbox.getChildren().addAll(imageView, nameLabel, avatarConfigPane);

        VBox messageVBox = new VBox();
        messageVBox.setAlignment(Pos.TOP_RIGHT);

        Label messageLabel = new Label(message);
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("align-right");
        VBox.setVgrow(messageLabel, javafx.scene.layout.Priority.ALWAYS);
        VBox.setMargin(messageLabel, new Insets(5, 0, 10, 0));

        messageVBox.getChildren().add(messageLabel);

        root.getChildren().addAll(hbox, messageVBox);

        return root;
    }

    public HBox createItemList(String videoName, String videoTime, VBox parentContainer, int indice) {
        HBox hBox = new HBox();
        hBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        hBox.setPrefHeight(50.0);
        hBox.setSpacing(5.0);
        hBox.setStyle("-fx-background-color: #acb2ee; -fx-background-radius: 15; -fx-border-radius: 15;");

        Label labelInScrollPane = new Label(videoName);
        labelInScrollPane.setPadding(new Insets(15, 0, 0, 0));

        ScrollPane scrollPane = new ScrollPane(labelInScrollPane);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setPrefHeight(20.0);
        scrollPane.setPrefWidth(69.0);

        scrollPane.setOnMouseEntered(event -> controller.startScrolling(scrollPane));
        scrollPane.setOnMouseExited(event -> controller.stopScrolling());

        Label timeLabel = new Label(videoTime);
        HBox.setHgrow(timeLabel, Priority.ALWAYS);

        ImageView infoImageView = new ImageView();
        infoImageView.setFitHeight(20.0);
        infoImageView.setFitWidth(20.0);
        infoImageView.setImage(new Image(getClass().getResourceAsStream("images/icons/detailed/info.png")));
        infoImageView.setCursor(Cursor.HAND);

        ImageView removeImageView = new ImageView();
        removeImageView.setFitHeight(20.0);
        removeImageView.setFitWidth(20.0);
        removeImageView
                .setImage(new Image(getClass().getResourceAsStream("images/icons/detailed/playlist_remove.png")));
        removeImageView.setCursor(Cursor.HAND);

        removeImageView.setOnMouseClicked(event -> {
            parentContainer.getChildren().remove(hBox);
            controller.removeVideoFromPlaylist(indice);
        });

        hBox.getChildren().addAll(scrollPane, timeLabel, infoImageView, removeImageView);

        VBox.setMargin(hBox, new Insets(0, 0, 5.0, 0));

        return hBox;
    }

}
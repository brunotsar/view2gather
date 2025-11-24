package com.view2gather;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DecimalFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.FileChooser;
import javafx.util.Duration;

public class VideoChatController {
    @FXML
    private MediaView mediaView;
    @FXML
    private ListView<String> chatList;
    @FXML
    private TextArea chatInput;
    @FXML
    private Pane sendButton, selectTransmPane, escolhAqvPane, configVideoPane, titleBarPane, qualityPane;
    @FXML
    private ImageView playBt, skipBt, volumeBt, settingsBt, chooseTransmBt, fullscreenBt, ppMediaView;
    @FXML
    private Slider timeSlider, volumeSlider;
    @FXML
    private Label timeVideoLabel, qualityConfigLabel;
    @FXML
    private Label videoNameLabel;
    @FXML
    private BorderPane containerBorder, containerBorderFull;
    @FXML
    private VBox videoBarVBox, chatVBox, qualitiesVBox, videoListVBox;
    @FXML
    private StackPane videoLayoutStack, windowPlayerStack;
    @FXML
    private AnchorPane telaFullscreen, telaWindow, configAnchor;
    @FXML
    private ScrollPane chatScrollPane;

    private MediaPlayer mediaPlayer;
    private static Timeline scrollTimeline;

    @FXML
    private void initialize() {
        effectSummonBars();
        fullScreenSetup();
        volumeIconChanger();
        volumeControl();
        volumeSliderFill();
        playerResize();
    }

    private void playerResize() {
        mediaView.fitWidthProperty().bind(containerBorder.widthProperty());
        mediaView.fitHeightProperty().bind(containerBorder.heightProperty());
        mediaView.setPreserveRatio(false);
    }

    private void setupTimer() {
        mediaPlayer.setOnReady(() -> {
            updateLabel(Duration.ZERO, mediaPlayer.getMedia().getDuration());
        });

        timeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (timeSlider.isValueChanging()) {
                double posicion = newValue.doubleValue() / 100;
                synchronizeTimer(posicion);
            }
            videoSliderFill();
        });

        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            double posicion = newValue.doubleValue() / 100;
            mediaPlayer.setVolume(posicion);
            volumeControl();
        });

        timeSlider.setOnMousePressed(event -> {
            if (!timeSlider.isValueChanging()) {
                double position = timeSlider.getValue() / 100;
                synchronizeTimer(position);

            }
        });

        mediaPlayer.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            if (!timeSlider.isValueChanging()) {
                timeSlider.setValue(newValue.toSeconds() / mediaPlayer.getTotalDuration().toSeconds() * 100);
            }
            updateLabel(newValue, mediaPlayer.getMedia().getDuration());
        });
    }

    private void synchronizeTimer(double posicion) {
        Duration durationV = mediaPlayer.getTotalDuration();
        Duration newDuration = durationV.multiply(posicion);
        mediaPlayer.seek(newDuration);
    }

    private void updateLabel(Duration currentTime, Duration totalDuration) {
        LocalTime currentTimeFormatted = LocalTime.ofSecondOfDay((long) currentTime.toSeconds());
        LocalTime totalTimeFormatted = LocalTime.ofSecondOfDay((long) totalDuration.toSeconds());
        String timeText = String.format("%s/%s",
                currentTimeFormatted.format(DateTimeFormatter.ofPattern("H:mm:ss")),
                totalTimeFormatted.format(DateTimeFormatter.ofPattern("H:mm:ss")));
        timeVideoLabel.setText(timeText);
    }

    private void fullScreenSetup() {
        volumeSlider.setValue(loadVolume());
        updatePlaylistUI();
        if (App.getMediaPlayer() != null) {
            mediaPlayer = App.getMediaPlayer();
            mediaView.setMediaPlayer(mediaPlayer);
            setupTimer();
            if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                String imagePath = "images/icons/white/pause_white.png";
                Image newImage = new Image(getClass().getResourceAsStream(imagePath));
                playBt.setImage(newImage);
                ppMediaView.setImage(newImage);
            } else {
                String imagePath = "images/icons/white/play_white.png";
                Image newImage = new Image(getClass().getResourceAsStream(imagePath));
                playBt.setImage(newImage);
                ppMediaView.setImage(newImage);
            }
            videoNameLabel.setText(App.getNameVideo());
        }
    }

    private void toggleFullScreen() throws IOException {
        if (App.getFullScreen()) {
            App.setRoot("video_chat", false);
        } else {
            App.setRoot("video_chatFullScreen", true);
        }
    }

    @FXML
    private void playVideo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Escolha os arquivos");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Video Files", "*.mp4", "*.mkv", "*.flv", "*.vob"));
        List<File> selectedFiles = fileChooser.showOpenMultipleDialog(App.getStage());
        App.getSelectedFilesMain().addAll(selectedFiles);
        if (selectTransmPane.isVisible()) {
            selectTransmPane.setVisible(false);
        }
        if (selectedFiles != null) {
            try {
                for (int i = 1; i < selectedFiles.size(); i++) {
                    File selectedFile = selectedFiles.get(i);
                    addNewVideo(selectedFile, i);
                }
                File selectedFile = selectedFiles.get(0);
                String videoPath = selectedFile.toURI().toString();
                Media media = new Media(videoPath);
                mediaPlayer = new MediaPlayer(media);
                mediaView.setMediaPlayer(mediaPlayer);
                App.setMediaPlayer(mediaPlayer);
                videoNameLabel.setText(selectedFile.getName().substring(0, selectedFile.getName().length() - 4));
                setupTimer();
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("Error creating MediaPlayer: " + e.getMessage());
            }
        } else {
            System.out.println("No file selected.");
        }
    }

    @FXML
    private void playAction() {
        if (mediaPlayer != null) {
            if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
                String imagePath = "images/icons/white/play_white.png";
                Image newImage = new Image(getClass().getResourceAsStream(imagePath));
                playBt.setImage(newImage);
                ppMediaView.setImage(newImage);
            } else {
                mediaPlayer.play();
                String imagePath = "images/icons/white/pause_white.png";
                Image newImage = new Image(getClass().getResourceAsStream(imagePath));
                playBt.setImage(newImage);
                ppMediaView.setImage(newImage);
            }
        }
    }

    @FXML
    private void chooseButtonFunction() {
        if (!selectTransmPane.isVisible()) {
            selectTransmPane.setVisible(true);
            configAnchor.setDisable(false);
        } else {
            selectTransmPane.setVisible(false);
            configAnchor.setDisable(true);
        }
    }

    @FXML
    private void settingsButtonFunction() {
        if (!configVideoPane.isVisible()) {
            configVideoPane.setVisible(true);
            configAnchor.setDisable(false);
        } else {
            configVideoPane.setVisible(false);
            configAnchor.setDisable(true);
        }
    }

    private void effectSummonBars() {
        Duration duration = Duration.millis(300);

        FadeTransition fadeInVideoBar = new FadeTransition(duration, videoBarVBox);
        fadeInVideoBar.setFromValue(0);
        fadeInVideoBar.setToValue(1);

        FadeTransition fadeInTitleBar = new FadeTransition(duration, titleBarPane);
        fadeInTitleBar.setFromValue(0);
        fadeInTitleBar.setToValue(1);

        FadeTransition fadeOutVideoBar = new FadeTransition(duration, videoBarVBox);
        fadeOutVideoBar.setFromValue(1);
        fadeOutVideoBar.setToValue(0);

        FadeTransition fadeOutTitleBar = new FadeTransition(duration, titleBarPane);
        fadeOutTitleBar.setFromValue(1);
        fadeOutTitleBar.setToValue(0);

        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(event -> {
            if (videoBarVBox.getOpacity() == 1) {
                fadeOutVideoBar.play();
                fadeOutTitleBar.play();
                videoBarVBox.setDisable(true);
                videoBarVBox.setManaged(false);
            }
        });

        videoBarVBox.setOnMouseEntered(event -> {
            pause.pause();
        });

        videoBarVBox.setOnMouseExited(event -> {
            pause.playFromStart();
        });

        videoLayoutStack.setOnMouseMoved(event -> {
            if (videoBarVBox.getOpacity() == 0) {
                fadeInVideoBar.play();
                fadeInTitleBar.play();
            }
            pause.playFromStart();
            videoBarVBox.setDisable(false);
            videoBarVBox.setManaged(true);
        });

        videoLayoutStack.setOnMouseEntered(event -> {
            pause.playFromStart();
            videoBarVBox.setDisable(false);
            videoBarVBox.setManaged(true);
        });

        videoLayoutStack.setOnMouseExited(event -> {
            pause.playFromStart();
        });
    }

    @FXML
    public void playPAPEffect() {
        ppMediaView.setOpacity(0);
        ppMediaView.setScaleX(0.5);
        ppMediaView.setScaleY(0.5);
        ppMediaView.setVisible(true);

        ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(100), ppMediaView);
        scaleTransition.setFromX(0.5);
        scaleTransition.setFromY(0.5);
        scaleTransition.setToX(1.5);
        scaleTransition.setToY(1.5);

        FadeTransition fadeTransition = new FadeTransition(Duration.millis(300), ppMediaView);
        fadeTransition.setFromValue(0);
        fadeTransition.setToValue(1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(2);

        SequentialTransition sequentialTransition = new SequentialTransition(scaleTransition, fadeTransition);

        sequentialTransition.setOnFinished(event -> ppMediaView.setVisible(false));

        sequentialTransition.play();
        playAction();
    }

    @FXML
    private void volumeSliderFill() {
        double porcentagem = volumeSlider.getValue();
        final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.##");
        String formattedProgress = DECIMAL_FORMAT.format(porcentagem);
        String style = String.format("-fx-background-color: linear-gradient(to right, #4e17e6 %s%%, #626262 %s%%);",
                formattedProgress.replace(',', '.'),
                formattedProgress.replace(',', '.'));
        Platform.runLater(() -> volumeSlider.lookup(".track").setStyle(style));
    }

    private void videoSliderFill() {
        double porcentagem = timeSlider.getValue();
        final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.##");
        String formattedProgress = DECIMAL_FORMAT.format(porcentagem);
        String style = String.format("-fx-background-color: linear-gradient(to right, #4e17e6 %s%%, #626262 %s%%);",
                formattedProgress.replace(',', '.'),
                formattedProgress.replace(',', '.'));
        Platform.runLater(() -> timeSlider.lookup(".track").setStyle(style));
    }

    @FXML
    private void volumeControl() {

        volumeBt.setOnMouseClicked(event -> {
            if (volumeSlider.getValue() != 0) {
                saveVolume(volumeSlider.getValue());
                volumeSlider.setValue(0);
            } else {
                volumeSlider.setValue(loadVolume());
            }
        });
        volumeBt.setOnMouseEntered(event -> {
            volumeSlider.setVisible(true);
            volumeSlider.setManaged(true);
        });
        volumeSlider.setOnMouseExited(event -> {
            volumeSlider.setVisible(false);
            volumeSlider.setManaged(false);
        });
        volumeSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.doubleValue() != 0) {
                saveVolume(newValue.doubleValue());
            }
            volumeSliderFill();
            volumeIconChanger();
        });
    }

    @FXML
    private void qualityAnimation() {
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(200), configVideoPane);
        slideOut.setToX(20);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), qualityPane);
        slideIn.setFromX(-10);

        slideOut.play();
        slideIn.play();
        configVideoPane.setVisible(false);
        slideIn.setOnFinished(event -> qualityPane.setVisible(true));
    }

    private void volumeIconChanger() {
        if (volumeSlider.getValue() > 50) {
            String imagePath = "images/icons/white/volume_max_white.png";
            Image newImage = new Image(getClass().getResourceAsStream(imagePath));
            volumeBt.setImage(newImage);
        } else if (volumeSlider.getValue() != 0) {
            String imagePath = "images/icons/white/volume_low_white.png";
            Image newImage = new Image(getClass().getResourceAsStream(imagePath));
            volumeBt.setImage(newImage);
        } else {
            String imagePath = "images/icons/white/volume_mute_white.png";
            Image newImage = new Image(getClass().getResourceAsStream(imagePath));
            volumeBt.setImage(newImage);
        }
    }

    private static void saveVolume(double volume) {
        String configPath = "src/main/resources/com/view2gather/configs/volume.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(configPath))) {
            writer.write(String.valueOf(volume));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Double loadVolume() {
        String configPath = "src/main/resources/com/view2gather/configs/volume.txt";
        try (BufferedReader reader = new BufferedReader(new FileReader(configPath))) {
            String line = reader.readLine();
            if (line != null) {
                return Double.parseDouble(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @FXML
    private void keyPressed(KeyEvent key) {
        if (key.getCode() == KeyCode.ESCAPE) {
            if (App.getFullScreen() == true) {
                fullscreenScene();
            }
        } else if (windowPlayerStack.isFocused() && key.getCode() == KeyCode.SPACE) {
            playPAPEffect();
            key.consume();
        } else if (key.getCode() == KeyCode.ENTER) {
            if (chatInput.isFocused()) {
                chatInput.getParent().requestFocus();
                sendMessage();
                key.consume();
            }
        }
    }

    private void sendMessage() {
        buildContainers chatMessage = new buildContainers(this);
        chatVBox.getChildren().add(chatMessage.createChatMessageSended("Send", chatInput.getText()));
        chatInput.clear();
        chatVBox.heightProperty().addListener((observable, oldValue, newValue) -> {
            chatScrollPane.setVvalue(1.0);
        });
    }
    private void updatePlaylistUI() {
        videoListVBox.getChildren().clear();

        List<File> fileList = App.getSelectedFilesMain();
        if (fileList != null) {
            for (int i = 1; i < fileList.size(); i++) {
                try {
                    addNewVideo(fileList.get(i), i);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    public void removeVideoFromPlaylist(int indice) {
        List<File> fileList = App.getSelectedFilesMain();
        if (indice != 0 && indice < fileList.size()) {
            fileList.remove(indice);
            App.setSelectedFilesMain(fileList);
            updatePlaylistUI();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Índice inválido", ButtonType.OK);
            alert.showAndWait();
        }
        System.out.println(fileList);
    }

    private void addNewVideo(File videoFile, int indice) throws IOException {
        buildContainers playerlist = new buildContainers(this);

        ProcessBuilder processBuilder = new ProcessBuilder(
                "ffmpeg", "-i", videoFile.getAbsolutePath(), "-hide_banner");
        Process process = processBuilder.start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("Duration:")) {
                    String duration = line.split("Duration: ")[1].split(",")[0].trim();

                    String[] timeParts = duration.split("\\.")[0].split(":");

                    int hours = Integer.parseInt(timeParts[0]);
                    int minutes = Integer.parseInt(timeParts[1]);
                    int seconds = Integer.parseInt(timeParts[2]);

                    String videoTimeFormatted = String.format("%d:%02d:%02d", hours, minutes, seconds);
                    String videoName = videoFile.getName().substring(0, videoFile.getName().length() - 4);

                    videoListVBox.getChildren()
                            .add(playerlist.createItemList(videoName, videoTimeFormatted, videoListVBox, indice));
                }
            }
        }
    }

    public void startScrolling(ScrollPane scrollPane) {
        scrollTimeline = new Timeline(
                new KeyFrame(Duration.millis(50), event -> {
                    double newValue = scrollPane.getHvalue() + 0.01;
                    if (newValue > 1.0) {
                        newValue = 0;
                    }
                    scrollPane.setHvalue(newValue);
                }));
        scrollTimeline.setCycleCount(Timeline.INDEFINITE);
        scrollTimeline.play();
    }

    public void stopScrolling() {
        if (scrollTimeline != null) {
            scrollTimeline.stop();
        }
    }

    @FXML
    private void fullscreenScene() {
        try {
            App.setVolumeAtual(volumeSlider.getValue());
            App.setNameVideo(videoNameLabel.getText());
            toggleFullScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}

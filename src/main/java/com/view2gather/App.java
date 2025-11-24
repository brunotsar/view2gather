package com.view2gather;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.net.URL;

import javafx.scene.media.MediaPlayer;

public class App extends Application {

    private static Scene scene;
    private static Stage stage;
    private static boolean isFullScreen;
    private static MediaPlayer mediaPlayer;
    private static String nameVideo;
    private static double volumeAtual;
    private static List<File> selectedFilesMain = new ArrayList<>();

    @Override
    public void start(Stage stage) throws IOException {
        App.stage = stage;
        scene = new Scene(loadFXML("video_chat"), 1280, 768);
        stage.setTitle("View2Gather");
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml, Boolean state) throws IOException {
        scene.setRoot(loadFXML(fxml));
        stage.setFullScreen(state);
        isFullScreen = !isFullScreen;
    }

    private static Parent loadFXML(String fxml) throws IOException {
        String fxmlPath = fxml + ".fxml";
        URL fxmlLocation = App.class.getResource(fxmlPath);

        if (fxmlLocation == null) {
            throw new IOException("FXML não encontrado: " + fxmlPath);
        } else {
            FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
            return fxmlLoader.load();
        }
    }

    static boolean getFullScreen() {
        return isFullScreen;
    }

    static void setMediaPlayer(MediaPlayer player) {
        mediaPlayer = player;
    }

    static MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

    public static Stage getStage() {
        return stage;
    }
    public static Scene getScene() {
        return scene;
    }

    public static void setSelectedFilesMain(List<File> selectedFilesMain) {
        App.selectedFilesMain = selectedFilesMain;
    }
    
    public static List<File> getSelectedFilesMain() {
        return selectedFilesMain;
    }

    public static String getNameVideo() {
        return nameVideo;
    }
    public static void setNameVideo(String nameVideo) {
        App.nameVideo = nameVideo;
    }
    public static double getVolumeAtual() {
        return volumeAtual;
    }
    public static void setVolumeAtual(double volumeAtual) {
        App.volumeAtual = volumeAtual;
    }
    public static void main(String[] args) {
        launch();
    }

}
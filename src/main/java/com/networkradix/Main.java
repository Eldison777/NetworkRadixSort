package com.networkradix;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.networkradix.ui.MainController;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        MainController controller = new MainController();

        Scene scene = new Scene(controller.getRoot(), 1100, 720);
        scene.getStylesheets().add(
            getClass().getResource("/style.css").toExternalForm()
        );

        stage.setTitle("RouterSort — IP Packet Visualizer");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
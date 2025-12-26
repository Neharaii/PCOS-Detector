package com.pcos.detector.service;

import java.io.File;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class PCOSDetectorApp extends Application {

    private PcosDetectionServiceImpl detectionService = new PcosDetectionServiceImpl();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("PCOS Detector");

        Label resultLabel = new Label("Select an image to predict PCOS");

        Button chooseImageBtn = new Button("Choose Image");
        chooseImageBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Ovarian Ultrasound Image");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File selectedFile = fileChooser.showOpenDialog(primaryStage);
            if (selectedFile != null) {
                String prediction = detectionService.predict(selectedFile.getAbsolutePath());
                resultLabel.setText("Prediction: " + prediction);
            } else {
                resultLabel.setText("No file selected.");
            }
        });

        VBox layout = new VBox(10);
        layout.getChildren().addAll(chooseImageBtn, resultLabel);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Scene scene = new Scene(layout, 400, 200);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

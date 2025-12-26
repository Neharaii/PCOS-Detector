package com.pcos.detector;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.Transition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

public class PCOSDetectorApp extends Application {

    Stage window;
    Scene mainScene, uploadScene;
    VBox cardMain, cardUpload;
    StackPane mainLayout, uploadLayout;

    @Override
    public void start(Stage primaryStage) {
        window = primaryStage;
        window.setTitle("PCOS Detector");

        // ===== Animated gradient background using JavaFX =====
        Stop[] stops1 = new Stop[] { new Stop(0, Color.web("#ffecd2")), new Stop(1, Color.web("#fcb69f")) };
        Stop[] stops2 = new Stop[] { new Stop(0, Color.web("#ff7e5f")), new Stop(1, Color.web("#feb47b")) };

        LinearGradient gradient1 = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops1);
        LinearGradient gradient2 = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE, stops2);

        mainLayout = new StackPane();
        uploadLayout = new StackPane();

        animateBackground(mainLayout, gradient1, gradient2);
        animateBackground(uploadLayout, gradient2, gradient1);

        // ===== Scene 1: Main Menu =====
        Label label1 = new Label("PCOS Detector");
        label1.getStyleClass().add("label");

        Button goToUploadBtn = new Button("Go to Upload Page");
        goToUploadBtn.getStyleClass().add("button");

        cardMain = new VBox(20);
        cardMain.getChildren().addAll(label1, goToUploadBtn);
        cardMain.getStyleClass().add("card");

        mainLayout.getChildren().add(cardMain);
        mainScene = new Scene(mainLayout, 500, 400);
        mainScene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

        playFadeAnimation(cardMain);

        // ===== Scene 2: Upload Page =====
        Label resultLabel = new Label("Upload an image to detect PCOS");
        resultLabel.getStyleClass().add("label");

        Button uploadBtn = new Button("Upload Image");
        uploadBtn.getStyleClass().add("button");

        Button backBtn = new Button("Back to Main Menu");
        backBtn.getStyleClass().add("button");
        

        cardUpload = new VBox(20);
        cardUpload.getChildren().addAll(resultLabel, uploadBtn, backBtn);
        cardUpload.getStyleClass().add("card");

        uploadLayout.getChildren().add(cardUpload);
        uploadScene = new Scene(uploadLayout, 500, 400);
        uploadScene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());

        // ===== Button Actions =====
        goToUploadBtn.setOnAction(e -> {
            playFadeAnimation(cardUpload);
            window.setScene(uploadScene);
        });

        backBtn.setOnAction(e -> {
            playFadeAnimation(cardMain);
            window.setScene(mainScene);
        });

        uploadBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File selectedFile = fileChooser.showOpenDialog(window);
            if (selectedFile != null) {
                String result = sendImageToAPI(selectedFile);
                resultLabel.setText(result);
            }
        });

        window.setScene(mainScene);
        window.show();
    }

    // ===== Fade-in animation =====
    private void playFadeAnimation(VBox node) {
        FadeTransition ft = new FadeTransition(Duration.millis(800), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    // ===== Animated background function =====
    private void animateBackground(Pane pane, Paint start, Paint end) {
        Transition transition = new Transition() {
            {
                setCycleDuration(Duration.seconds(10));
                setCycleCount(Transition.INDEFINITE);
                setAutoReverse(true);
                setInterpolator(Interpolator.EASE_BOTH);
            }

            @Override
            protected void interpolate(double frac) {
                if (start instanceof LinearGradient && end instanceof LinearGradient) {
                    pane.setBackground(new Background(new BackgroundFill(
                        frac < 0.5 ? start : end,
                        CornerRadii.EMPTY,
                        null
                    )));
                }
            }
        };
        transition.play();
    }

    // ===== Backend API method =====
    private String sendImageToAPI(File imageFile) {
        try {
            String boundary = "JavaFXBoundary123";
            String CRLF = "\r\n";

            StringBuilder sb = new StringBuilder();
            sb.append("--").append(boundary).append(CRLF);
            sb.append("Content-Disposition: form-data; name=\"file\"; filename=\"")
              .append(imageFile.getName()).append("\"").append(CRLF);
            sb.append("Content-Type: ").append(Files.probeContentType(imageFile.toPath())).append(CRLF);
            sb.append(CRLF);

            byte[] fileBytes = Files.readAllBytes(imageFile.toPath());
            byte[] headerBytes = sb.toString().getBytes();
            byte[] footerBytes = (CRLF + "--" + boundary + "--" + CRLF).getBytes();

            byte[] finalBytes = new byte[headerBytes.length + fileBytes.length + footerBytes.length];
            System.arraycopy(headerBytes, 0, finalBytes, 0, headerBytes.length);
            System.arraycopy(fileBytes, 0, finalBytes, headerBytes.length, fileBytes.length);
            System.arraycopy(footerBytes, 0, finalBytes, headerBytes.length + fileBytes.length, footerBytes.length);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI("http://localhost:9092/detect/image"))
                    .header("Content-Type", "multipart/form-data;boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(finalBytes))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();

        } catch (Exception e) {
            e.printStackTrace();
            return "Error sending image!";
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}


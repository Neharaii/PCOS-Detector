package com.pcos.detector.dataset;

import java.io.File;

import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;

public class LoadModel {

    public static void main(String[] args) {

        try {
            // Path of trained model
            String modelPath =
                    "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/model/pcos_cnn_model.zip";

            // Load model
            MultiLayerNetwork model =
                    ModelSerializer.restoreMultiLayerNetwork(new File(modelPath));

            // Success message
            System.out.println("✅ PCOS CNN Model loaded successfully!");
            System.out.println("Number of layers: " + model.getnLayers());

        } catch (Exception e) {
            System.out.println("❌ Failed to load model");
            e.printStackTrace();
        }
    }
}

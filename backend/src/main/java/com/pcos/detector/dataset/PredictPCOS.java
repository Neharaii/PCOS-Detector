package com.pcos.detector.dataset;

import java.io.File;

import org.datavec.image.loader.NativeImageLoader;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;

public class PredictPCOS {

    public static void main(String[] args) throws Exception {

        // 1️⃣ Load trained model
        String modelPath =
                "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/model/pcos_cnn_model.zip";

        MultiLayerNetwork model =
                ModelSerializer.restoreMultiLayerNetwork(new File(modelPath));

        System.out.println("✅ Model loaded successfully!");

        // 2️⃣ Image path (TEST IMAGE)
        String testImagePath =
                "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/test/PCOS/PCOS2.jpg";

        int height = 128;
        int width = 128;
        int channels = 1; // grayscale

        // 3️⃣ Load & preprocess image (SAME AS TRAINING)
        NativeImageLoader loader =
                new NativeImageLoader(height, width, channels);

        INDArray image = loader.asMatrix(new File(testImagePath));

        ImagePreProcessingScaler scaler =
                new ImagePreProcessingScaler(0, 1);

        scaler.transform(image);

        // 4️⃣ Predict
        INDArray output = model.output(image);

        double normalProb = output.getDouble(0, 0);
        double pcosProb   = output.getDouble(0, 1);

        System.out.println("🔍 Prediction probabilities:");
        System.out.println("Normal : " + normalProb);
        System.out.println("PCOS   : " + pcosProb);

        // 5️⃣ Threshold-based decision (IMPORTANT)
        double THRESHOLD = 0.7;

        if (pcosProb >= THRESHOLD) {
            System.out.println("🧬 Final Prediction: PCOS");
        } else {
            System.out.println("🧬 Final Prediction: NORMAL");
        }
    }
}

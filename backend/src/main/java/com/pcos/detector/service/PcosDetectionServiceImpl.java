package com.pcos.detector.service;

import java.io.File;

import org.datavec.image.loader.NativeImageLoader;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class PcosDetectionServiceImpl implements PcosDetectionService {

    private MultiLayerNetwork model;
    
    // Define the model path inside the resources folder
    private static final String MODEL_CLASSPATH = "models/pcos_cnn_model.zip";

    public PcosDetectionServiceImpl() {
        try {
            // Load the model from the application's classpath (resources folder)
            // This ensures it works regardless of where the application is run.
            ClassPathResource resource = new ClassPathResource(MODEL_CLASSPATH);
            
            // For Deeplearning4j (DL4J) to load the model, it sometimes needs a temporary File object
            // or a path, as its ModelSerializer.restoreMultiLayerNetwork often doesn't accept an InputStream directly.
            // We'll stream it to a temp file and load it, or try to load directly if possible.
            // Using a simple File loading approach with ClassPathResource:
            File modelFile = resource.getFile();
            model = ModelSerializer.restoreMultiLayerNetwork(modelFile);

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Failed to load Deeplearning4j model from " + MODEL_CLASSPATH);
            e.printStackTrace();
            // Depending on your application's requirements, you might want to throw a RuntimeException here
            // to prevent the service from starting if the model is essential.
            throw new RuntimeException("Model initialization failed. See logs for details.", e);
        }
    }

    @Override
    public String predict(String imagePath) {
        // Check if the model was loaded successfully before proceeding
        if (model == null) {
            return "Prediction service is unavailable: Model failed to load.";
        }

        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                return "Image not found at path: " + imagePath;
            }
            
            // --- Model Preprocessing Parameters ---
            int height = 128;
            int width = 128;
            int channels = 1; // Assuming grayscale images for ultrasound

            // 1. Load the image and convert it to a matrix (INDArray)
            NativeImageLoader loader = new NativeImageLoader(height, width, channels);
            INDArray image = loader.asMatrix(imageFile);

            // 2. Scale the pixel values from 0-255 to 0-1 (Normalization)
            ImagePreProcessingScaler scaler = new ImagePreProcessingScaler(0, 1);
            scaler.transform(image); // 

            // 3. Run the prediction
            INDArray output = model.output(image);
            double normalProb = output.getDouble(0, 0);
            double pcosProb   = output.getDouble(0, 1);

            // 4. Determine the prediction result
            double THRESHOLD = 0.7;
            String confidenceString = String.format("%.2f", Math.max(normalProb, pcosProb) * 100);

            if (pcosProb >= THRESHOLD) {
                return "PCOS Detected (" + confidenceString + "% confidence)";
            } else {
                return "Normal (" + confidenceString + "% confidence)";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Error during prediction: " + e.getMessage();
        }
    }
}
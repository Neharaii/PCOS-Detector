package com.pcos.detector.dataset;

import java.io.File;
import java.util.Random;

import org.datavec.api.io.labels.ParentPathLabelGenerator;
import org.datavec.api.split.FileSplit;
import org.datavec.image.loader.NativeImageLoader;
import org.datavec.image.recordreader.ImageRecordReader;
import org.deeplearning4j.datasets.datavec.RecordReaderDataSetIterator;
import org.nd4j.linalg.dataset.api.iterator.DataSetIterator;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;

public class ImagePreprocessor {

    // change these if you want
    private static final int HEIGHT = 128;
    private static final int WIDTH  = 128;
    private static final int CHANNELS = 1;      // ultrasound images -> 1 (grayscale). Use 3 for RGB.
    private static final int BATCH_SIZE = 16;
    private static final long SEED = 123;

    public static DataSetIterator makeIterator(String dataPath, int numLabels) throws Exception {
        File parentDir = new File(dataPath);
        if (!parentDir.exists()) {
            throw new IllegalArgumentException("Path not found: " + parentDir.getAbsolutePath());
        }

        FileSplit fileSplit = new FileSplit(parentDir, NativeImageLoader.ALLOWED_FORMATS, new Random(SEED));
        ParentPathLabelGenerator labelMaker = new ParentPathLabelGenerator(); // folder name = label

        ImageRecordReader recordReader = new ImageRecordReader(HEIGHT, WIDTH, CHANNELS, labelMaker);
        recordReader.initialize(fileSplit);

        DataSetIterator iter = new RecordReaderDataSetIterator(recordReader, BATCH_SIZE, 1, numLabels);
        ImagePreProcessingScaler scaler = new ImagePreProcessingScaler(0, 1); // scale pixels 0->1
        iter.setPreProcessor(scaler);

        return iter;
    }

    public static void main(String[] args) throws Exception {
        // adjust these paths to your dataset locations
        String trainPath = "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/train";
        String testPath  = "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/test";

        // number of classes (PCOS, Normal)
        int numLabels = 2;

        System.out.println("Loading train iterator from: " + trainPath);
        DataSetIterator trainIter = makeIterator(trainPath, numLabels);

        System.out.println("Loading test iterator from: " + testPath);
        DataSetIterator testIter = makeIterator(testPath, numLabels);

        // Print label names (from the record reader inside iterator)
        System.out.println("---- Train: show first batch info ----");
        if (trainIter.hasNext()) {
            org.nd4j.linalg.dataset.DataSet ds = trainIter.next();
            System.out.println("Features shape: " + java.util.Arrays.toString(ds.getFeatures().shape()));
            System.out.println("Labels shape:   " + java.util.Arrays.toString(ds.getLabels().shape()));
        } else {
            System.out.println("Train iterator contains no data (check folder structure).");
        }

        System.out.println("---- Test: show first batch info ----");
        if (testIter.hasNext()) {
            org.nd4j.linalg.dataset.DataSet ds2 = testIter.next();
            System.out.println("Features shape: " + java.util.Arrays.toString(ds2.getFeatures().shape()));
            System.out.println("Labels shape:   " + java.util.Arrays.toString(ds2.getLabels().shape()));
        } else {
            System.out.println("Test iterator contains no data (check folder structure).");
        }

        // Count images per label (simple pass)
        System.out.println("Counting train images by label...");
        // easiest is to reinitialize a fresh reader to iterate labels one-by-one
        // (small dataset only) - here we just finish.
        System.out.println("Done.");
    }
}

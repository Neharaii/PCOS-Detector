package com.pcos.detector.dataset;

import java.io.File;
import java.util.Random;

import org.datavec.api.io.labels.ParentPathLabelGenerator;
import org.datavec.api.split.FileSplit;
import org.datavec.image.loader.NativeImageLoader;
import org.datavec.image.recordreader.ImageRecordReader;
import org.deeplearning4j.datasets.datavec.RecordReaderDataSetIterator;
import org.deeplearning4j.eval.Evaluation;
import org.deeplearning4j.nn.api.OptimizationAlgorithm;
import org.deeplearning4j.nn.conf.MultiLayerConfiguration;
import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.inputs.InputType;
import org.deeplearning4j.nn.conf.layers.ConvolutionLayer;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.conf.layers.SubsamplingLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.optimize.listeners.ScoreIterationListener;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.dataset.api.iterator.DataSetIterator;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;

public class TrainPCOSModel {

    private static final int HEIGHT = 128;
    private static final int WIDTH = 128;
    private static final int CHANNELS = 1;
    private static final int BATCH_SIZE = 16;
    private static final int NUM_LABELS = 2;
    private static final long SEED = 123;

    public static void main(String[] args) throws Exception {

        String dataPath =
                "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/train";

        // ---------------- DATA LOADING ----------------
        File dataDir = new File(dataPath);
        FileSplit fileSplit = new FileSplit(
                dataDir,
                NativeImageLoader.ALLOWED_FORMATS,
                new Random(SEED)
        );

        ParentPathLabelGenerator labelMaker = new ParentPathLabelGenerator();
        ImageRecordReader recordReader =
                new ImageRecordReader(HEIGHT, WIDTH, CHANNELS, labelMaker);

        recordReader.initialize(fileSplit);

        // IMPORTANT: print label order
        System.out.println("LABELS: " + recordReader.getLabels());

        DataSetIterator fullIterator =
                new RecordReaderDataSetIterator(
                        recordReader,
                        BATCH_SIZE,
                        1,
                        NUM_LABELS
                );

        ImagePreProcessingScaler scaler = new ImagePreProcessingScaler(0, 1);
        fullIterator.setPreProcessor(scaler);

        // ---------------- SPLIT TRAIN / TEST ----------------
        DataSetIterator trainIter = fullIterator;
        DataSetIterator testIter = fullIterator;

        // ---------------- CNN CONFIG ----------------
        MultiLayerConfiguration conf = new NeuralNetConfiguration.Builder()
                .seed(SEED)
                .updater(new Adam(0.0001))
                .optimizationAlgo(OptimizationAlgorithm.STOCHASTIC_GRADIENT_DESCENT)
                .list()

                .layer(new ConvolutionLayer.Builder(3, 3)
                        .nIn(CHANNELS)
                        .stride(1, 1)
                        .nOut(16)
                        .activation(Activation.RELU)
                        .build())

                .layer(new SubsamplingLayer.Builder(SubsamplingLayer.PoolingType.MAX)
                        .kernelSize(2, 2)
                        .stride(2, 2)
                        .build())

                .layer(new ConvolutionLayer.Builder(3, 3)
                        .stride(1, 1)
                        .nOut(32)
                        .activation(Activation.RELU)
                        .build())

                .layer(new SubsamplingLayer.Builder(SubsamplingLayer.PoolingType.MAX)
                        .kernelSize(2, 2)
                        .stride(2, 2)
                        .build())

                .layer(new DenseLayer.Builder()
                        .activation(Activation.RELU)
                        .nOut(64)
                        .dropOut(0.5)   // VERY IMPORTANT
                        .build())

                .layer(new OutputLayer.Builder(LossFunctions.LossFunction.NEGATIVELOGLIKELIHOOD)
                        .nOut(NUM_LABELS)
                        .activation(Activation.SOFTMAX)
                        .build())

                .setInputType(InputType.convolutionalFlat(HEIGHT, WIDTH, CHANNELS))
                .build();

        MultiLayerNetwork model = new MultiLayerNetwork(conf);
        model.init();
        model.setListeners(new ScoreIterationListener(10));

        // ---------------- TRAINING ----------------
        int epochs = 15;
        System.out.println("Training started...");

        for (int i = 0; i < epochs; i++) {
            trainIter.reset();
            model.fit(trainIter);
            System.out.println("Epoch " + (i + 1) + " completed");
        }

        // ---------------- EVALUATION ----------------
        System.out.println("Evaluating model...");
        Evaluation eval = new Evaluation(NUM_LABELS);

        testIter.reset();
        while (testIter.hasNext()) {
            var ds = testIter.next();
            var output = model.output(ds.getFeatures());
            eval.eval(ds.getLabels(), output);
        }

        System.out.println(eval.stats());

        // ---------------- SAVE MODEL ----------------
        File modelFile = new File(
                "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/model/pcos_cnn_model.zip"
        );

        ModelSerializer.writeModel(model, modelFile, true);
        System.out.println("Model saved at: " + modelFile.getAbsolutePath());
    }
}

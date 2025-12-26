package com.pcos.detector.dataset;

import org.deeplearning4j.nn.conf.NeuralNetConfiguration;
import org.deeplearning4j.nn.conf.inputs.InputType;
import org.deeplearning4j.nn.conf.layers.ConvolutionLayer;
import org.deeplearning4j.nn.conf.layers.DenseLayer;
import org.deeplearning4j.nn.conf.layers.OutputLayer;
import org.deeplearning4j.nn.conf.layers.SubsamplingLayer;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.nd4j.linalg.activations.Activation;
import org.nd4j.linalg.learning.config.Adam;
import org.nd4j.linalg.lossfunctions.LossFunctions;

public class CNNModel {

    public static MultiLayerNetwork buildModel(
            int height,
            int width,
            int channels,
            int numClasses
    ) {

        NeuralNetConfiguration.ListBuilder builder =
                new NeuralNetConfiguration.Builder()
                        .seed(123)
                        .updater(new Adam(0.0001))   // safer LR
                        .list();

        // ---------------- CONV BLOCK 1 ----------------
        builder.layer(new ConvolutionLayer.Builder(3, 3)
                .nIn(channels)
                .stride(1, 1)
                .nOut(32)
                .activation(Activation.RELU)
                .build());

        builder.layer(new SubsamplingLayer.Builder(SubsamplingLayer.PoolingType.MAX)
                .kernelSize(2, 2)
                .stride(2, 2)
                .build());

        // ---------------- CONV BLOCK 2 ----------------
        builder.layer(new ConvolutionLayer.Builder(3, 3)
                .stride(1, 1)
                .nOut(64)
                .activation(Activation.RELU)
                .build());

        builder.layer(new SubsamplingLayer.Builder(SubsamplingLayer.PoolingType.MAX)
                .kernelSize(2, 2)
                .stride(2, 2)
                .build());

        // ---------------- DENSE ----------------
        builder.layer(new DenseLayer.Builder()
                .nOut(128)
                .activation(Activation.RELU)
                .dropOut(0.5)   // VERY IMPORTANT
                .build());

        // ---------------- OUTPUT ----------------
        builder.layer(new OutputLayer.Builder(LossFunctions.LossFunction.NEGATIVELOGLIKELIHOOD)
                .nOut(numClasses)
                .activation(Activation.SOFTMAX)
                .build());

        builder.setInputType(
                InputType.convolutionalFlat(height, width, channels)
        );

        MultiLayerNetwork model = new MultiLayerNetwork(builder.build());
        model.init();

        return model;
    }
}

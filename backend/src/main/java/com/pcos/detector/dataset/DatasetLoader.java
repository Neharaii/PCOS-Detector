package com.pcos.detector.dataset;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

public class DatasetLoader {

    public static void main(String[] args) {
        String trainPath = "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/train";
        String testPath  = "C:/Users/Sanika/Downloads/zip (1)/src/main/java/com/pcos/detector/dataset/test";

        loadImages(trainPath);
        loadImages(testPath);
    }

    public static void loadImages(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.exists()) {
            System.out.println("❌ Folder not found: " + folderPath);
            return;
        }

        File[] classFolders = folder.listFiles();

        if (classFolders != null) {
            for (File classFolder : classFolders) {
                if (classFolder.isDirectory()) {
                    File[] images = classFolder.listFiles();
                    if (images != null) {
                        for (File imgFile : images) {
                            try {
                                BufferedImage img = ImageIO.read(imgFile);
                                if (img != null) {
                                    System.out.println("✅ Loaded image: " + imgFile.getName() +
                                                       " | Class: " + classFolder.getName());
                                } else {
                                    System.out.println("⚠️ Skipped (not an image): " + imgFile.getName());
                                }
                            } catch (Exception e) {
                                System.out.println("❌ Error reading: " + imgFile.getName());
                            }
                        }
                    }
                }
            }
        }
    }
}

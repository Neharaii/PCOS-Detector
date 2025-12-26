package com.pcos.detector.controller;

import com.pcos.detector.service.PcosDetectionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/detect")
public class PcosDetectionController {

    private final PcosDetectionService detectionService;

    public PcosDetectionController(PcosDetectionService detectionService) {
        this.detectionService = detectionService;
    }

    @PostMapping("/image")
    public String detectPcos(@RequestParam("file") MultipartFile file) throws IOException {
        File tempFile = File.createTempFile("upload-", file.getOriginalFilename());
        file.transferTo(tempFile);

        String result = detectionService.predict(tempFile.getAbsolutePath());

        tempFile.delete();

        return result;
    }
}

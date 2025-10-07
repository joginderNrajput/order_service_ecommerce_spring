package com.learning.order_service.controllers;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/api/yaml")
public class YamlController {

    @GetMapping("/process1")
    public ResponseEntity<String> processYamlZip() {
        try {
            String inputZip = "/home/joginder-singh/Study/SpringBoot with Microservices/Order Service/src/main/java/com/learning/order_service/input_files/dashboard_server 1.zip";
            String outputZip = "/home/joginder-singh/Study/SpringBoot with Microservices/Order Service/src/main/java/com/learning/order_service/output_files/dashboard_server_modified.zip";

//            YamlZipProcessor.processZip(inputZip, outputZip);

            return ResponseEntity.ok("✅ Processing completed. Output written to: " + outputZip);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("❌ Error: " + e.getMessage());
        }
    }

    @GetMapping("/process")
    public ResponseEntity<FileSystemResource> processZipFile() throws IOException {
        // Step 1: Take input from known directory
        Path inputDir = Paths.get("/home/joginder-singh/Study/SpringBoot with Microservices/Order Service/src/main/java/com/learning/order_service/input_files");
        Path inputPath = inputDir.resolve("tableau_dashboard_template 1.zip");
        File inputFile = inputPath.toFile();

        if (!inputFile.exists()) {
            return ResponseEntity.badRequest()
                    .body(null);
        }

        // Step 2: Process zip (returns temp output File)
        File processedZip = YamlZipProcessor.processZip(inputFile, 123456L);

        // Step 3: Save output in desired directory
        Path outDir = Paths.get("/home/joginder-singh/Study/SpringBoot with Microservices/Order Service/src/main/java/com/learning/order_service/output_files");
        Files.createDirectories(outDir);

        Path finalOutput = outDir.resolve("processed_" + System.currentTimeMillis() + ".zip");
        Files.move(processedZip.toPath(), finalOutput, StandardCopyOption.REPLACE_EXISTING);

        // Step 4: Return file for download
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + finalOutput.getFileName())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(finalOutput));
    }


}
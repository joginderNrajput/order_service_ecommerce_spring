package com.learning.order_service.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.*;


public class YamlZipProcessor {

    public static final ObjectMapper mapper = new ObjectMapper(new YAMLFactory()
            .enable(YAMLGenerator.Feature.LITERAL_BLOCK_STYLE)
            .enable(YAMLGenerator.Feature.MINIMIZE_QUOTES)
            .disable(YAMLGenerator.Feature.SPLIT_LINES)
    );


    private static final String UUID_REGEX =
            "\\b[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\b";

    private static final String OUTPUT_DIR =
            "/home/joginder-singh/Study/SpringBoot with Microservices/Order Service/src/main/java/com/learning/order_service/output_files";

    private static final Map<String, String> uuidMap = new HashMap<>();
    private static final Map<String, String> jobIdMap = new HashMap<>();




    public static File processZip(File inputZip, Long jobId) throws IOException {
        Path tempDir = Files.createTempDirectory("unzipped_");

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(inputZip))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path filePath = tempDir.resolve(entry.getName());
                if (!entry.isDirectory()) {
                    Files.createDirectories(filePath.getParent());
                    try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                        zis.transferTo(fos);
                    }
                }
            }
        }

        Files.walk(tempDir)
                .filter(path -> path.toString().endsWith(".yaml") || path.toString().endsWith(".yml"))
                .forEach(path -> YamlZipProcessor.processYamlFile(path, jobId));

        Path outputZipPath = Files.createTempFile("processed_", ".zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outputZipPath.toFile()))) {
            Files.walk(tempDir)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            String relativePath = tempDir.relativize(path).toString();
                            zos.putNextEntry(new ZipEntry(relativePath));
                            Files.copy(path, zos);
                            zos.closeEntry();
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
        }

        return outputZipPath.toFile();
    }


    public static void processYamlFile(Path yamlPath, Long jobId) {
        try {
            JsonNode root = mapper.readTree(yamlPath.toFile());

            if (root instanceof ObjectNode objectNode) {
                replaceUuidsAndJobIds(objectNode, jobId);
                updateJobIdAndChartName(objectNode, null);
                mapper.writeValue(yamlPath.toFile(), objectNode);
            }

        } catch (Exception e) {
            System.err.println("Failed to process file: " + yamlPath + " - " + e.getMessage());
        }
    }

    private static void replaceUuidsAndJobIds(JsonNode node, Long jobId) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            objectNode.fieldNames().forEachRemaining(field -> {
                JsonNode value = objectNode.get(field);

                if (value.isTextual()) {
                    String text = value.asText();

                    if (field.equalsIgnoreCase("jobId")) {
                        // Replace jobId with mapped UUID (your logic)
                        String newJobId = jobIdMap.computeIfAbsent(text, k -> UUID.randomUUID().toString());
                        objectNode.put(field, newJobId);

                    } else if (field.equalsIgnoreCase("uuid")) {
                        // Replace ONLY if the key is "uuid"
                        String newUuid = uuidMap.computeIfAbsent(text, k -> UUID.randomUUID().toString());
                        objectNode.put(field, newUuid);

                    } else if (field.equalsIgnoreCase("sql")) {
                        // Update SQL queries with jobId
                        String updatedSql = replaceJobIdInSql(text, jobId);
                        objectNode.put(field, updatedSql);

                    } else {
                        // Replace jobId placeholders only, no random UUID replacements
                        String updated = replaceEmbeddedJobIds(text, jobId);
                        updated = replaceJobIdPlaceholders(updated, jobId);

                        if (!updated.equals(text)) {
                            objectNode.put(field, updated);
                        }
                    }

                } else {
                    replaceUuidsAndJobIds(value, jobId);
                }
            });
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                replaceUuidsAndJobIds(item, jobId);
            }
        }
    }


    private static String replaceJobIdInSql(String sql, Long jobId) {
        if (sql == null) return null;
        if (jobId == null) return sql;

        String jobIdValue = jobId.toString();

        return sql
                .replace("<job_id>", jobIdValue)

                .replaceAll("(?i)jobid\\s*=\\s*[a-zA-Z0-9\\-]+", "job_id = " + jobIdValue)

                .replaceAll("(?i)jobid\\s*IN\\s*\\([^)]+\\)", "job_id IN (" + jobIdValue + ")")

                .replaceAll("(?i)jobid\\s*IN\\s*\\[[^]]+\\]", "job_id IN (" + jobIdValue + ")");
    }


    private static String replaceJobIdPlaceholders(String text, Long jobId) {
        if (text == null || jobId == null) return text;
        return text.replace("<job_id>", jobId.toString());
    }




    private static void updateJobIdAndChartName(JsonNode node, String parentJobId) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            String currentJobId;

            if (objectNode.has("jobId")) {
                String oldJobId = objectNode.get("jobId").asText();
                String newJobId = jobIdMap.computeIfAbsent(oldJobId, k -> UUID.randomUUID().toString());
                objectNode.put("jobId", newJobId);
                currentJobId = newJobId;
            } else {
                currentJobId = parentJobId;
            }

            if (objectNode.has("chartName") && currentJobId != null) {
                String chartName = objectNode.get("chartName").asText();
                objectNode.put("chartName", chartName + "_" + currentJobId);
            }

            objectNode.fieldNames().forEachRemaining(field -> {
                updateJobIdAndChartName(objectNode.get(field), currentJobId);
            });

        } else if (node.isArray()) {
            for (JsonNode item : node) {
                updateJobIdAndChartName(item, parentJobId);
            }
        }
    }

    private static String replaceEmbeddedUuids(String text) {
        Pattern pattern = Pattern.compile(UUID_REGEX);
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String old = matcher.group();
            String newUuid = uuidMap.computeIfAbsent(old, k -> UUID.randomUUID().toString());
            matcher.appendReplacement(sb, newUuid);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String replaceEmbeddedJobIds(String text, Long jobId) {
        Pattern pattern = Pattern.compile("(?i)(jobid\\s*=\\s*)([a-zA-Z0-9\\-]+)");
        Matcher matcher = pattern.matcher(text);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String prefix = matcher.group(1);
            matcher.appendReplacement(sb, prefix + jobId);
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    public static boolean isUuid(String str) {
        try {
            UUID.fromString(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

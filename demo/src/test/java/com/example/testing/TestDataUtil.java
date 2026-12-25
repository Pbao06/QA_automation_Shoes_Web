package com.example.testing;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
public class TestDataUtil {
    public TestDataUtil(){

    }
    public static String resolveResourcePath(String relativePath) {
        String normalized = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
        URL resource = TestDataUtil.class.getClassLoader().getResource(normalized);
        // line above is find path 
        if (resource == null) {
            throw new IllegalArgumentException("Test resource not found on classpath: " + normalized);
        }

        if ("file".equalsIgnoreCase(resource.getProtocol())) {
            try {
                Path path = Paths.get(resource.toURI());
                return path.toAbsolutePath().toString();
            } catch (URISyntaxException e) {
                throw new IllegalStateException("Invalid URI for resource: " + normalized, e);
            }
        }
        // if package is JAR ( the file or folder is wrapped by JAR)
        // Fallback when running from inside a packaged JAR
        try (InputStream in = resource.openStream()) {
            String fileName = Paths.get(normalized).getFileName().toString();
            Path tempFile = Files.createTempFile("testdata-", "-" + fileName);
            tempFile.toFile().deleteOnExit();
            Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            return tempFile.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to extract resource to temp file: " + normalized, e);
        }
    }
}

package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ComprehensionAudioStorage {

    private final Path ROOT_LOCATION = Paths.get("./storage/comprehension_audios");

    public ComprehensionAudioStorage() {
        try {
            Files.createDirectories(ROOT_LOCATION);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize comprehension audio directory", e);
        }
    }

    public String store(MultipartFile file, UUID sessionId, int itemIndex) {
        try {
            if (file == null || file.isEmpty()) {
                return null;
            }
            String filename = sessionId.toString() + "_" + itemIndex + ".wav";
            Path destinationFile = this.ROOT_LOCATION.resolve(Paths.get(filename)).normalize().toAbsolutePath();

            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return destinationFile.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store comprehension audio locally.", e);
        }
    }

    public Path load(UUID sessionId, int itemIndex) {
        String filename = sessionId.toString() + "_" + itemIndex + ".wav";
        return ROOT_LOCATION.resolve(filename);
    }
}

package com.nicosoftware.bitbybit.entities.assessment.readingsession.infrastructure.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalAudioStorageStrategy implements AudioStorageStrategy {

    private final Path ROOT_LOCATION = Paths.get("./storage/audios");

    public LocalAudioStorageStrategy() {
        try {
            Files.createDirectories(ROOT_LOCATION);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize local storage directory", e);
        }
    }

    @Override
    public String store(MultipartFile file, UUID sessionId) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("Failed to store empty file");
            }
            String filename = sessionId.toString() + ".wav";
            Path destinationFile =
                    this.ROOT_LOCATION.resolve(Paths.get(filename)).normalize().toAbsolutePath();

            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return destinationFile.toString();

        } catch (IOException e) {
            throw new RuntimeException("Failed to store file locally.", e);
        }
    }


}

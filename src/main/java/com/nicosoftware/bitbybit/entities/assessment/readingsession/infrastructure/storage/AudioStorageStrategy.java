package com.nicosoftware.bitbybit.entities.assessment.readingsession.infrastructure.storage;

import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

public interface AudioStorageStrategy {
    String store(MultipartFile file, UUID sessionId);
}

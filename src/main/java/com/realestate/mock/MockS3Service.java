// MockS3Service.java
package com.realestate.mock;

import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class MockS3Service {

    private static final String MOCK_S3_BASE_URL = "https://mock-s3.realestate.com/";

    public String generatePresignedUrl(String fileName, String contentType) {
        String fileId = UUID.randomUUID().toString();
        return MOCK_S3_BASE_URL + "uploads/" + fileId + "/" + fileName;
    }

    public String uploadFile(byte[] fileData, String fileName) {
        String fileId = UUID.randomUUID().toString();
        // Mock upload - just return URL
        return MOCK_S3_BASE_URL + "files/" + fileId + "/" + fileName;
    }
}
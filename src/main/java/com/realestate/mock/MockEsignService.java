// MockEsignService.java
package com.realestate.mock;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

@Service
public class MockEsignService {

    public String generateSignature(String signerName, String signatureData) {
        // Generate mock signature hash
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        String signatureString = signerName + ":" + signatureData + ":" + timestamp;
        return Base64.getEncoder().encodeToString(signatureString.getBytes());
    }

    public boolean verifySignature(String signature, String signerName) {
        // Mock verification - always returns true
        return signature != null && !signature.isEmpty();
    }

    public String generateSignatureDocument(String leaseId, String landlordSig, String tenantSig) {
        return "https://mock-esign.realestate.com/documents/" + leaseId + "/signed.pdf";
    }
}
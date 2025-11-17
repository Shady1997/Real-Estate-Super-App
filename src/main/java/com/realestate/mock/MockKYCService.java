// MockKYCService.java
package com.realestate.mock;

import com.realestate.auth.enums.KycStatus;
import org.springframework.stereotype.Service;
import java.util.Random;

@Service
public class MockKYCService {

    private final Random random = new Random(12345);

    public KycStatus performKYC(String nationalId, String fullName) {
        // Mock KYC check - 80% approval rate
        int score = random.nextInt(100);
        if (score < 80) {
            return KycStatus.APPROVED;
        } else if (score < 95) {
            return KycStatus.PENDING;
        } else {
            return KycStatus.REJECTED;
        }
    }

    public boolean verifyIdentity(String nationalId, String documentImage) {
        // Mock identity verification
        return nationalId != null && !nationalId.isEmpty();
    }
}
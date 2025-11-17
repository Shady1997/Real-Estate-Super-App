package com.realestate.leases.service;

import com.realestate.leases.dto.*;

public interface LeaseService {
    LeaseResponse createLease(LeaseRequest request);
    LeaseResponse getLeaseById(String id);
    LeaseResponse signLease(String id, LeaseSignRequest request);
}
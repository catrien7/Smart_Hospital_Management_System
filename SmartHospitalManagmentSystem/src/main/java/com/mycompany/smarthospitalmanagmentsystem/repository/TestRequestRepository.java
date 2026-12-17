package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.TestRequest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TestRequestRepository {

    private final Map<String, TestRequest> testRequests = new LinkedHashMap<>();

    public void save(TestRequest testRequest) {
        testRequests.put(testRequest.getRequestId(), testRequest);
    }

    public Optional<TestRequest> findById(String requestId) {
        return Optional.ofNullable(testRequests.get(requestId));
    }

    public List<TestRequest> findAll() {
        return new ArrayList<>(testRequests.values());
    }

    public List<TestRequest> findByConsultationId(String consultationId) {
        return testRequests.values()
                .stream()
                .filter(request -> request.getConsultationId().equals(consultationId))
                .toList();
    }

    public boolean deleteById(String requestId) {
        return testRequests.remove(requestId) != null;
    }
}
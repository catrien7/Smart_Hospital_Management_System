package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.TestRequest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** File-backed repository for requested medical tests. */
public class TestRequestRepository {
    private final Map<String, TestRequest> testRequests;
    private final FileHandler<Map<String, TestRequest>> storage = new FileHandler<>();
    private final String fileName;

    public TestRequestRepository() { this("data/clinical/test-requests.dat"); }

    public TestRequestRepository(String fileName) {
        this.fileName = fileName;
        Map<String, TestRequest> loaded = storage.load(fileName);
        this.testRequests = loaded == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(loaded);
    }

    public synchronized void save(TestRequest request) {
        String id = request.getRequestId();
        TestRequest previous = testRequests.put(id, request);
        try { persist(); }
        catch (RuntimeException ex) {
            if (previous == null) testRequests.remove(id);
            else testRequests.put(id, previous);
            throw ex;
        }
    }
    public synchronized Optional<TestRequest> findById(String id) {
        return Optional.ofNullable(testRequests.get(id));
    }
    public synchronized List<TestRequest> findAll() {
        return new ArrayList<>(testRequests.values());
    }
    public synchronized List<TestRequest> findByConsultationId(String consultationId) {
        return testRequests.values().stream()
                .filter(r -> r.getConsultationId().equals(consultationId)).toList();
    }
    public synchronized boolean deleteById(String id) {
        TestRequest old = testRequests.remove(id);
        if (old == null) return false;
        try { persist(); return true; }
        catch (RuntimeException ex) { testRequests.put(id, old); throw ex; }
    }
    private void persist() { storage.save(new LinkedHashMap<>(testRequests), fileName); }
}

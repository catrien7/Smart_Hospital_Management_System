package com.mycompany.smarthospitalmanagmentsystem.domain.clinical;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import com.mycompany.smarthospitalmanagmentsystem.validation.*;

public class TestRequest implements Serializable {

    private static final long serialVersionUID = 1L;

  private final String RequestId;
  private final String ConsultationId;
  private final TestType TestType;
  private final String Description;
  private final LocalDateTime RequestDate;

  public TestRequest(
        String RequestId,
        String consultationId,
        TestType testType,
        String description,
        LocalDateTime requestDate) {
    this.RequestId = Validator.requiredText(RequestId, "Request ID");
    this.ConsultationId = Validator.requiredText(consultationId, "Consultation ID");
    this.TestType = Objects.requireNonNull(testType, "Test type cannot be null.");
    this.Description = description == null ? "" : description.trim();
    this.RequestDate = Objects.requireNonNull(requestDate);
}


public String getRequestId() {
  return RequestId;
}

public String getConsultationId() {
  return ConsultationId;
}

public TestType getTestType() {
  return TestType;
}

public String getDescription() {
  return Description;
}

public LocalDateTime getRequestDate() {
  return RequestDate;
}


}

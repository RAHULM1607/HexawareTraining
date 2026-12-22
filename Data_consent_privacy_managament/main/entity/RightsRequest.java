package entity;

import java.time.LocalDate;

public class RightsRequest {
    private int requestId;
    private int principalId;
    private String requestType;
    private String requestStatus;
    private LocalDate requestDate;
    private LocalDate dueDate;
    private LocalDate completedDate;
    private String rejectionReason;

    public RightsRequest() {
    }

    public RightsRequest(int requestId, int principalId, String requestType, String requestStatus, LocalDate requestDate, LocalDate dueDate, LocalDate completedDate, String rejectionReason) {
        this.requestId = requestId;
        this.principalId = principalId;
        this.requestType = requestType;
        this.requestStatus = requestStatus;
        this.requestDate = requestDate;
        this.dueDate = dueDate;
        this.completedDate = completedDate;
        this.rejectionReason = rejectionReason;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(int principalId) {
        this.principalId = principalId;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}

package entity;

import java.time.LocalDateTime;

public class ConsentRecord {
    private int consentId;
    private int principalId;
    private int purposeId;
    private String consentStatus;
    private LocalDateTime consentDate;
    private LocalDateTime expiryDate;

    public ConsentRecord() {
    }

    public ConsentRecord(int consentId, int principalId, int purposeId, String consentStatus, LocalDateTime consentDate, LocalDateTime expiryDate) {
        this.consentId = consentId;
        this.principalId = principalId;
        this.purposeId = purposeId;
        this.consentStatus = consentStatus;
        this.consentDate = consentDate;
        this.expiryDate = expiryDate;
    }

    public int getConsentId() {
        return consentId;
    }

    public void setConsentId(int consentId) {
        this.consentId = consentId;
    }

    public int getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(int principalId) {
        this.principalId = principalId;
    }

    public int getPurposeId() {
        return purposeId;
    }

    public void setPurposeId(int purposeId) {
        this.purposeId = purposeId;
    }

    public String getConsentStatus() {
        return consentStatus;
    }

    public void setConsentStatus(String consentStatus) {
        this.consentStatus = consentStatus;
    }

    public LocalDateTime getConsentDate() {
        return consentDate;
    }

    public void setConsentDate(LocalDateTime consentDate) {
        this.consentDate = consentDate;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
}

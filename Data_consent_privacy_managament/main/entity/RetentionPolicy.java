package entity;

public class RetentionPolicy {
    private int policyId;
    private int categoryId;
    private int retentionDays;
    private boolean legalHold;
    private String policyDescription;

    public RetentionPolicy() {
    }

    public RetentionPolicy(int policyId, int categoryId, int retentionDays, boolean legalHold, String policyDescription) {
        this.policyId = policyId;
        this.categoryId = categoryId;
        this.retentionDays = retentionDays;
        this.legalHold = legalHold;
        this.policyDescription = policyDescription;
    }

    public int getPolicyId() {
        return policyId;
    }

    public void setPolicyId(int policyId) {
        this.policyId = policyId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getRetentionDays() {
        return retentionDays;
    }

    public void setRetentionDays(int retentionDays) {
        this.retentionDays = retentionDays;
    }

    public boolean getLegalHold() {
        return legalHold;
    }

    public void setLegalHold(boolean legalHold) {
        this.legalHold = legalHold;
    }

    public String getPolicyDescription() {
        return policyDescription;
    }

    public void setPolicyDescription(String policyDescription) {
        this.policyDescription = policyDescription;
    }
}

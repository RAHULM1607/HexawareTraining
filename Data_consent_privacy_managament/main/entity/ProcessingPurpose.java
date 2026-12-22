package entity;

public class ProcessingPurpose {
    private int purposeId;
    private String purposeName;
    private String description;

    public ProcessingPurpose() {
    }

    public ProcessingPurpose(int purposeId, String purposeName, String description) {
        this.purposeId = purposeId;
        this.purposeName = purposeName;
        this.description = description;
    }

    public int getPurposeId() {
        return purposeId;
    }

    public void setPurposeId(int purposeId) {
        this.purposeId = purposeId;
    }

    public String getPurposeName() {
        return purposeName;
    }

    public void setPurposeName(String purposeName) {
        this.purposeName = purposeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

package entity;

public class PurposeDataCategory {
    private int purposeId;
    private int categoryId;

    public PurposeDataCategory() {
    }

    public PurposeDataCategory(int purposeId, int categoryId) {
        this.purposeId = purposeId;
        this.categoryId = categoryId;
    }

    public int getPurposeId() {
        return purposeId;
    }

    public void setPurposeId(int purposeId) {
        this.purposeId = purposeId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
}

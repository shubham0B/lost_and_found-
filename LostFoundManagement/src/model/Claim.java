package model;

import java.sql.Timestamp;

/**
 * Model class representing an ownership claim submitted by a student.
 */
public class Claim {

    private int claimId;
    private int itemId;
    private String itemName;
    private String itemType;
    private String itemCategory;
    private int userId;
    private String userName;
    private String userEmail;
    private String userPhone;
    private String studentId;
    private String proofDescription;
    private String claimStatus; // "PENDING", "APPROVED", "REJECTED"
    private Timestamp claimDate;
    private Integer reviewedBy;
    private String reviewerName;
    private String adminRemarks;
    private Timestamp updatedAt;

    public Claim() {
    }

    public Claim(int claimId, int itemId, int userId, String proofDescription,
                 String claimStatus, Timestamp claimDate, Integer reviewedBy,
                 String adminRemarks, Timestamp updatedAt) {
        this.claimId = claimId;
        this.itemId = itemId;
        this.userId = userId;
        this.proofDescription = proofDescription;
        this.claimStatus = claimStatus;
        this.claimDate = claimDate;
        this.reviewedBy = reviewedBy;
        this.adminRemarks = adminRemarks;
        this.updatedAt = updatedAt;
    }

    public Claim(int itemId, int userId, String proofDescription) {
        this.itemId = itemId;
        this.userId = userId;
        this.proofDescription = proofDescription;
        this.claimStatus = "PENDING";
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }

    public String getItemCategory() { return itemCategory; }
    public void setItemCategory(String itemCategory) { this.itemCategory = itemCategory; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getProofDescription() { return proofDescription; }
    public void setProofDescription(String proofDescription) { this.proofDescription = proofDescription; }

    public String getClaimStatus() { return claimStatus; }
    public void setClaimStatus(String claimStatus) { this.claimStatus = claimStatus; }

    public Timestamp getClaimDate() { return claimDate; }
    public void setClaimDate(Timestamp claimDate) { this.claimDate = claimDate; }

    public Integer getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(Integer reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public String getAdminRemarks() { return adminRemarks; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Claim{" +
                "claimId=" + claimId +
                ", itemId=" + itemId +
                ", userId=" + userId +
                ", claimStatus='" + claimStatus + '\'' +
                '}';
    }
}

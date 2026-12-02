package model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Model class representing a reported Item (LOST or FOUND).
 */
public class Item {

    private int itemId;
    private int userId;
    private String userName;     // Joined for display
    private String userEmail;    // Joined for display
    private String userPhone;    // Joined for display
    private String userDepartment;
    private String itemName;
    private String category;
    private String itemType;    // "LOST" or "FOUND"
    private String location;
    private Date itemDate;
    private String description;
    private String imagePath;
    private String status;      // PENDING, APPROVED, AVAILABLE, CLAIM_PENDING, RETURNED, REJECTED, CLOSED
    private Timestamp createdAt;

    public Item() {
    }

    public Item(int itemId, int userId, String itemName, String category, String itemType,
                String location, Date itemDate, String description, String imagePath,
                String status, Timestamp createdAt) {
        this.itemId = itemId;
        this.userId = userId;
        this.itemName = itemName;
        this.category = category;
        this.itemType = itemType;
        this.location = location;
        this.itemDate = itemDate;
        this.description = description;
        this.imagePath = imagePath;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Item(int userId, String itemName, String category, String itemType,
                String location, Date itemDate, String description, String imagePath, String status) {
        this.userId = userId;
        this.itemName = itemName;
        this.category = category;
        this.itemType = itemType;
        this.location = location;
        this.itemDate = itemDate;
        this.description = description;
        this.imagePath = imagePath;
        this.status = status;
    }

    public boolean isLost() {
        return "LOST".equalsIgnoreCase(itemType);
    }

    public boolean isFound() {
        return "FOUND".equalsIgnoreCase(itemType);
    }

    public boolean isClaimable() {
        return "AVAILABLE".equalsIgnoreCase(status) || "APPROVED".equalsIgnoreCase(status);
    }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public String getUserDepartment() { return userDepartment; }
    public void setUserDepartment(String userDepartment) { this.userDepartment = userDepartment; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getItemType() { return itemType; }
    public void setItemType(String itemType) { this.itemType = itemType; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Date getItemDate() { return itemDate; }
    public void setItemDate(Date itemDate) { this.itemDate = itemDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Item{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", category='" + category + '\'' +
                ", itemType='" + itemType + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}

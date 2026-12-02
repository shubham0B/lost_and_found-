package model;

import java.sql.Timestamp;

/**
 * Model class representing an audit history log for an item.
 */
public class ItemHistory {

    private int historyId;
    private int itemId;
    private String itemName;
    private Integer adminId;
    private String adminName;
    private String action;
    private String remarks;
    private Timestamp actionDate;

    public ItemHistory() {
    }

    public ItemHistory(int historyId, int itemId, Integer adminId, String action, String remarks, Timestamp actionDate) {
        this.historyId = historyId;
        this.itemId = itemId;
        this.adminId = adminId;
        this.action = action;
        this.remarks = remarks;
        this.actionDate = actionDate;
    }

    public ItemHistory(int itemId, Integer adminId, String action, String remarks) {
        this.itemId = itemId;
        this.adminId = adminId;
        this.action = action;
        this.remarks = remarks;
    }

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }

    public String getAdminName() { return adminName; }
    public void setAdminName(String adminName) { this.adminName = adminName; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public Timestamp getActionDate() { return actionDate; }
    public void setActionDate(Timestamp actionDate) { this.actionDate = actionDate; }

    @Override
    public String toString() {
        return "ItemHistory{" +
                "historyId=" + historyId +
                ", itemId=" + itemId +
                ", action='" + action + '\'' +
                ", actionDate=" + actionDate +
                '}';
    }
}

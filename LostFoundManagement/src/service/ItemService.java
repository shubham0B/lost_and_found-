package service;

import dao.HistoryDAO;
import dao.ItemDAO;
import model.Item;
import model.ItemHistory;
import util.ImageUtil;
import util.Validation;

import java.io.File;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Service managing item reports, image processing, searching and admin review.
 */
public class ItemService {

    private final ItemDAO itemDAO;
    private final HistoryDAO historyDAO;

    public ItemService() {
        this.itemDAO = new ItemDAO();
        this.historyDAO = new HistoryDAO();
    }

    public ItemService(ItemDAO itemDAO, HistoryDAO historyDAO) {
        this.itemDAO = itemDAO;
        this.historyDAO = historyDAO;
    }

    /**
     * Reports a lost item by a student.
     */
    public boolean reportLostItem(int userId, String name, String category, String location,
                                 LocalDate date, String description, File imageFile) throws Exception {
        return reportLostItemWithResult(userId, name, category, location, date, description, imageFile) != null;
    }

    public Item reportLostItemWithResult(int userId, String name, String category, String location,
                                         LocalDate date, String description, File imageFile) throws Exception {
        return createReportWithResult(userId, name, category, "LOST", location, date, description, imageFile);
    }

    /**
     * Reports a found item by a student.
     */
    public boolean reportFoundItem(int userId, String name, String category, String location,
                                  LocalDate date, String description, File imageFile) throws Exception {
        return reportFoundItemWithResult(userId, name, category, location, date, description, imageFile) != null;
    }

    public Item reportFoundItemWithResult(int userId, String name, String category, String location,
                                          LocalDate date, String description, File imageFile) throws Exception {
        return createReportWithResult(userId, name, category, "FOUND", location, date, description, imageFile);
    }

    private boolean createReport(int userId, String name, String category, String type, String location,
                                 LocalDate date, String description, File imageFile) throws Exception {
        return createReportWithResult(userId, name, category, type, location, date, description, imageFile) != null;
    }

    public Item createReportWithResult(int userId, String name, String category, String type, String location,
                                       LocalDate date, String description, File imageFile) throws Exception {
        if (!Validation.isNotEmpty(name)) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        if (!Validation.isNotEmpty(category) || "Select Category".equalsIgnoreCase(category)) {
            throw new IllegalArgumentException("Please select a valid item category.");
        }
        if (!Validation.isNotEmpty(location)) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Please select a valid date.");
        }
        if (!Validation.isNotEmpty(description)) {
            throw new IllegalArgumentException("Please provide a description with distinguishing features.");
        }

        String imagePath = null;
        if (imageFile != null && imageFile.exists()) {
            imagePath = ImageUtil.saveUploadedImage(imageFile);
        }

        // New reports are saved in AVAILABLE status so students immediately see items in search
        String initialStatus = "AVAILABLE";

        Item item = new Item(userId, name.trim(), category.trim(), type.toUpperCase(),
                location.trim(), Date.valueOf(date), description.trim(), imagePath, initialStatus);

        boolean success = itemDAO.createItem(item);
        if (success) {
            historyDAO.addHistory(new ItemHistory(
                    item.getItemId(),
                    null,
                    "REPORT_SUBMITTED",
                    type + " item report created for: " + name
            ));
            return item;
        }
        return null;
    }

    public List<Item> searchItems(String keyword, String category, String location, String itemType, String dateStr, String status) throws SQLException {
        return itemDAO.searchItems(keyword, category, location, itemType, dateStr, status);
    }

    public List<Item> getUserReports(int userId) throws SQLException {
        return itemDAO.findByUserId(userId);
    }

    public Item getItemById(int itemId) throws SQLException {
        return itemDAO.findById(itemId);
    }

    public List<Item> getPendingItemReports() throws SQLException {
        return itemDAO.getAllPending();
    }

    public List<Item> getAllItems() throws SQLException {
        return itemDAO.getAllItems();
    }

    public boolean approveItemReport(int itemId, int adminId, String remarks) throws SQLException {
        boolean ok = itemDAO.updateStatus(itemId, "AVAILABLE");
        if (ok) {
            historyDAO.addHistory(new ItemHistory(
                    itemId,
                    adminId,
                    "REPORT_APPROVED",
                    (remarks != null && !remarks.isEmpty()) ? remarks : "Report verified and marked AVAILABLE."
            ));
        }
        return ok;
    }

    public boolean rejectItemReport(int itemId, int adminId, String remarks) throws SQLException {
        boolean ok = itemDAO.updateStatus(itemId, "REJECTED");
        if (ok) {
            historyDAO.addHistory(new ItemHistory(
                    itemId,
                    adminId,
                    "REPORT_REJECTED",
                    (remarks != null && !remarks.isEmpty()) ? remarks : "Report rejected by administrator."
            ));
        }
        return ok;
    }

    public boolean deleteItem(int itemId) throws SQLException {
        return itemDAO.deleteItem(itemId);
    }
}

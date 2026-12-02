package service;

import dao.ClaimDAO;
import dao.HistoryDAO;
import dao.ItemDAO;
import model.Claim;
import model.Item;
import model.ItemHistory;
import util.Validation;

import java.sql.SQLException;
import java.util.List;

/**
 * Service managing claim submissions, administrative reviews, and transactional handovers.
 */
public class ClaimService {

    private final ClaimDAO claimDAO;
    private final ItemDAO itemDAO;
    private final HistoryDAO historyDAO;

    public ClaimService() {
        this.claimDAO = new ClaimDAO();
        this.itemDAO = new ItemDAO();
        this.historyDAO = new HistoryDAO();
    }

    public ClaimService(ClaimDAO claimDAO, ItemDAO itemDAO, HistoryDAO historyDAO) {
        this.claimDAO = claimDAO;
        this.itemDAO = itemDAO;
        this.historyDAO = historyDAO;
    }

    /**
     * Submits an ownership claim on a found item.
     */
    public boolean submitClaim(int itemId, int userId, String proofDescription) throws Exception {
        if (!Validation.isNotEmpty(proofDescription)) {
            throw new IllegalArgumentException("Please provide a description of proof / unique identifying features.");
        }

        Item item = itemDAO.findById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Item does not exist.");
        }

        // Student cannot claim their own reported item
        if (item.getUserId() == userId) {
            throw new IllegalArgumentException("You reported this item yourself; you cannot submit a claim on your own report.");
        }

        // Check if item is currently in a state that accepts claims
        if (!"AVAILABLE".equalsIgnoreCase(item.getStatus()) && !"APPROVED".equalsIgnoreCase(item.getStatus())) {
            throw new IllegalArgumentException("This item is currently not available for claiming (Status: " + item.getStatus() + ").");
        }

        // Prevent duplicate claims by the same student on the same item
        if (claimDAO.hasUserClaimedItem(userId, itemId)) {
            throw new IllegalArgumentException("You have already submitted an active claim for this item.");
        }

        Claim claim = new Claim(itemId, userId, proofDescription.trim());
        boolean success = claimDAO.createClaim(claim);

        if (success) {
            historyDAO.addHistory(new ItemHistory(
                    itemId,
                    null,
                    "CLAIM_SUBMITTED",
                    "Ownership claim submitted by User ID " + userId
            ));
        }

        return success;
    }

    public List<Claim> getUserClaims(int userId) throws SQLException {
        return claimDAO.findByUserId(userId);
    }

    public List<Claim> getPendingClaims() throws SQLException {
        return claimDAO.getPendingClaims();
    }

    public List<Claim> getAllClaims() throws SQLException {
        return claimDAO.getAllClaims();
    }

    public boolean approveClaim(int claimId, int itemId, int adminId, String remarks) throws SQLException {
        return claimDAO.approveClaimWithTransaction(claimId, itemId, adminId, remarks);
    }

    public boolean rejectClaim(int claimId, int itemId, int adminId, String remarks) throws SQLException {
        return claimDAO.rejectClaim(claimId, itemId, adminId, remarks);
    }

    public boolean markItemReturned(int itemId, int adminId, String remarks) throws SQLException {
        return claimDAO.markItemReturnedWithTransaction(itemId, adminId, remarks);
    }
}

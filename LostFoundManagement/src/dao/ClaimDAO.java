package dao;

import database.DBConnection;
import model.Claim;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Claims and Transactional handovers.
 */
public class ClaimDAO {

    public boolean createClaim(Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (item_id, user_id, proof_description, claim_status) VALUES (?, ?, ?, 'PENDING')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getItemId());
            ps.setInt(2, claim.getUserId());
            ps.setString(3, claim.getProofDescription().trim());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        claim.setClaimId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean hasUserClaimedItem(int userId, int itemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE user_id = ? AND item_id = ? AND claim_status IN ('PENDING', 'APPROVED')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public Claim findById(int claimId) throws SQLException {
        String sql = "SELECT c.*, i.item_name, i.item_type, i.category AS item_category, " +
                     "u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.student_id, " +
                     "admin.name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "LEFT JOIN users admin ON c.reviewed_by = admin.user_id " +
                     "WHERE c.claim_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToClaim(rs);
                }
            }
        }
        return null;
    }

    public List<Claim> findByUserId(int userId) throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.*, i.item_name, i.item_type, i.category AS item_category, " +
                     "u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.student_id, " +
                     "admin.name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "LEFT JOIN users admin ON c.reviewed_by = admin.user_id " +
                     "WHERE c.user_id = ? ORDER BY c.claim_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToClaim(rs));
                }
            }
        }
        return list;
    }

    public List<Claim> getAllClaims() throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.*, i.item_name, i.item_type, i.category AS item_category, " +
                     "u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.student_id, " +
                     "admin.name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "LEFT JOIN users admin ON c.reviewed_by = admin.user_id " +
                     "ORDER BY c.claim_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToClaim(rs));
            }
        }
        return list;
    }

    public List<Claim> getPendingClaims() throws SQLException {
        List<Claim> list = new ArrayList<>();
        String sql = "SELECT c.*, i.item_name, i.item_type, i.category AS item_category, " +
                     "u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.student_id, " +
                     "admin.name AS reviewer_name " +
                     "FROM claims c " +
                     "JOIN items i ON c.item_id = i.item_id " +
                     "JOIN users u ON c.user_id = u.user_id " +
                     "LEFT JOIN users admin ON c.reviewed_by = admin.user_id " +
                     "WHERE c.claim_status = 'PENDING' ORDER BY c.claim_date ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToClaim(rs));
            }
        }
        return list;
    }

    public int countPendingClaims() throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE claim_status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int countUserPendingClaims(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM claims WHERE user_id = ? AND claim_status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /**
     * Database transaction: Approves the designated claim, rejects other pending claims for this item,
     * updates the item status to CLAIM_PENDING (ready for verification/handover), and records history.
     */
    public boolean approveClaimWithTransaction(int claimId, int itemId, int adminId, String remarks) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getNewConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Approve selected claim
            String approveSql = "UPDATE claims SET claim_status = 'APPROVED', reviewed_by = ?, admin_remarks = ? WHERE claim_id = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(approveSql)) {
                ps1.setInt(1, adminId);
                ps1.setString(2, remarks);
                ps1.setInt(3, claimId);
                ps1.executeUpdate();
            }

            // 2. Reject other pending claims for this item
            String rejectOthersSql = "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, " +
                                     "admin_remarks = 'Another claimant was verified and approved.' " +
                                     "WHERE item_id = ? AND claim_id != ? AND claim_status = 'PENDING'";
            try (PreparedStatement ps2 = conn.prepareStatement(rejectOthersSql)) {
                ps2.setInt(1, adminId);
                ps2.setInt(2, itemId);
                ps2.setInt(3, claimId);
                ps2.executeUpdate();
            }

            // 3. Update item status to CLAIM_PENDING (awaiting physical handover/verification)
            String updateItemSql = "UPDATE items SET status = 'CLAIM_PENDING' WHERE item_id = ?";
            try (PreparedStatement ps3 = conn.prepareStatement(updateItemSql)) {
                ps3.setInt(1, itemId);
                ps3.executeUpdate();
            }

            // 4. Log in item_history
            String logHistorySql = "INSERT INTO item_history (item_id, admin_id, action, remarks) VALUES (?, ?, 'CLAIM_APPROVED', ?)";
            try (PreparedStatement ps4 = conn.prepareStatement(logHistorySql)) {
                ps4.setInt(1, itemId);
                ps4.setInt(2, adminId);
                ps4.setString(3, "Claim ID " + claimId + " approved. Remarks: " + remarks);
                ps4.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback Transaction on error
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Rejects an individual claim with administrative remarks and history record.
     */
    public boolean rejectClaim(int claimId, int itemId, int adminId, String remarks) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getNewConnection();
            conn.setAutoCommit(false);

            String sql = "UPDATE claims SET claim_status = 'REJECTED', reviewed_by = ?, admin_remarks = ? WHERE claim_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, adminId);
                ps.setString(2, remarks);
                ps.setInt(3, claimId);
                ps.executeUpdate();
            }

            String logSql = "INSERT INTO item_history (item_id, admin_id, action, remarks) VALUES (?, ?, 'CLAIM_REJECTED', ?)";
            try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                ps.setInt(1, itemId);
                ps.setInt(2, adminId);
                ps.setString(3, "Claim ID " + claimId + " rejected. Remarks: " + remarks);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Database transaction: Marks an item as RETURNED (after handover), sets status and records audit history.
     */
    public boolean markItemReturnedWithTransaction(int itemId, int adminId, String remarks) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getNewConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Update item status to RETURNED
            String updateSql = "UPDATE items SET status = 'RETURNED' WHERE item_id = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(updateSql)) {
                ps1.setInt(1, itemId);
                ps1.executeUpdate();
            }

            // 2. Insert audit log in item_history
            String historySql = "INSERT INTO item_history (item_id, admin_id, action, remarks) VALUES (?, ?, 'ITEM_RETURNED', ?)";
            try (PreparedStatement ps2 = conn.prepareStatement(historySql)) {
                ps2.setInt(1, itemId);
                ps2.setInt(2, adminId);
                ps2.setString(3, (remarks != null && !remarks.trim().isEmpty()) ? remarks : "Item handed over to rightful owner.");
                ps2.executeUpdate();
            }

            conn.commit(); // Commit Transaction
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    private Claim mapResultSetToClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim(
                rs.getInt("claim_id"),
                rs.getInt("item_id"),
                rs.getInt("user_id"),
                rs.getString("proof_description"),
                rs.getString("claim_status"),
                rs.getTimestamp("claim_date"),
                rs.getObject("reviewed_by") != null ? rs.getInt("reviewed_by") : null,
                rs.getString("admin_remarks"),
                rs.getTimestamp("updated_at")
        );
        try {
            claim.setItemName(rs.getString("item_name"));
            claim.setItemType(rs.getString("item_type"));
            claim.setItemCategory(rs.getString("item_category"));
            claim.setUserName(rs.getString("user_name"));
            claim.setUserEmail(rs.getString("user_email"));
            claim.setUserPhone(rs.getString("user_phone"));
            claim.setStudentId(rs.getString("student_id"));
            claim.setReviewerName(rs.getString("reviewer_name"));
        } catch (SQLException ignored) {}
        return claim;
    }
}

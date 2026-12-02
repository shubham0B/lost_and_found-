package dao;

import database.DBConnection;
import model.ItemHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for audit trail logs in item_history table.
 */
public class HistoryDAO {

    public boolean addHistory(ItemHistory history) throws SQLException {
        String sql = "INSERT INTO item_history (item_id, admin_id, action, remarks) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, history.getItemId());
            if (history.getAdminId() != null) {
                ps.setInt(2, history.getAdminId());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, history.getAction());
            ps.setString(4, history.getRemarks());
            return ps.executeUpdate() > 0;
        }
    }

    public List<ItemHistory> findByItemId(int itemId) throws SQLException {
        List<ItemHistory> list = new ArrayList<>();
        String sql = "SELECT h.*, i.item_name, u.name AS admin_name " +
                     "FROM item_history h " +
                     "JOIN items i ON h.item_id = i.item_id " +
                     "LEFT JOIN users u ON h.admin_id = u.user_id " +
                     "WHERE h.item_id = ? ORDER BY h.action_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToHistory(rs));
                }
            }
        }
        return list;
    }

    public List<ItemHistory> getAllHistory() throws SQLException {
        List<ItemHistory> list = new ArrayList<>();
        String sql = "SELECT h.*, i.item_name, u.name AS admin_name " +
                     "FROM item_history h " +
                     "JOIN items i ON h.item_id = i.item_id " +
                     "LEFT JOIN users u ON h.admin_id = u.user_id " +
                     "ORDER BY h.action_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToHistory(rs));
            }
        }
        return list;
    }

    public List<ItemHistory> getRecentHistory(int limit) throws SQLException {
        List<ItemHistory> list = new ArrayList<>();
        String sql = "SELECT h.*, i.item_name, u.name AS admin_name " +
                     "FROM item_history h " +
                     "JOIN items i ON h.item_id = i.item_id " +
                     "LEFT JOIN users u ON h.admin_id = u.user_id " +
                     "ORDER BY h.action_date DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToHistory(rs));
                }
            }
        }
        return list;
    }

    private ItemHistory mapResultSetToHistory(ResultSet rs) throws SQLException {
        ItemHistory h = new ItemHistory(
                rs.getInt("history_id"),
                rs.getInt("item_id"),
                rs.getObject("admin_id") != null ? rs.getInt("admin_id") : null,
                rs.getString("action"),
                rs.getString("remarks"),
                rs.getTimestamp("action_date")
        );
        try {
            h.setItemName(rs.getString("item_name"));
            h.setAdminName(rs.getString("admin_name"));
        } catch (SQLException ignored) {}
        return h;
    }
}

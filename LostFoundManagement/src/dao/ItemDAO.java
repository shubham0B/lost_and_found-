package dao;

import database.DBConnection;
import model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Item operations (Reporting, Searching, Filtering, Approving).
 */
public class ItemDAO {

    public boolean createItem(Item item) throws SQLException {
        String sql = "INSERT INTO items (user_id, item_name, category, item_type, location, item_date, description, image_path, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getUserId());
            ps.setString(2, item.getItemName().trim());
            ps.setString(3, item.getCategory().trim());
            ps.setString(4, item.getItemType().toUpperCase());
            ps.setString(5, item.getLocation().trim());
            ps.setDate(6, item.getItemDate());
            ps.setString(7, item.getDescription().trim());
            ps.setString(8, item.getImagePath());
            ps.setString(9, item.getStatus() != null ? item.getStatus() : "PENDING");

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        item.setItemId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean updateItem(Item item) throws SQLException {
        String sql = "UPDATE items SET item_name = ?, category = ?, location = ?, item_date = ?, " +
                     "description = ?, image_path = ? WHERE item_id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getLocation());
            ps.setDate(4, item.getItemDate());
            ps.setString(5, item.getDescription());
            ps.setString(6, item.getImagePath());
            ps.setInt(7, item.getItemId());
            ps.setInt(8, item.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(int itemId, String newStatus) throws SQLException {
        String sql = "UPDATE items SET status = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public Item findById(int itemId) throws SQLException {
        String sql = "SELECT i.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.department AS user_department " +
                     "FROM items i " +
                     "JOIN users u ON i.user_id = u.user_id " +
                     "WHERE i.item_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItem(rs);
                }
            }
        }
        return null;
    }

    public List<Item> findByUserId(int userId) throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT i.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.department AS user_department " +
                     "FROM items i " +
                     "JOIN users u ON i.user_id = u.user_id " +
                     "WHERE i.user_id = ? ORDER BY i.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToItem(rs));
                }
            }
        }
        return list;
    }

    public List<Item> searchItems(String keyword, String category, String location, String itemType, String dateStr, String status) throws SQLException {
        List<Item> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT i.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.department AS user_department " +
                "FROM items i " +
                "JOIN users u ON i.user_id = u.user_id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (status != null && !status.isEmpty() && !"ALL".equalsIgnoreCase(status)) {
            sql.append("AND i.status = ? ");
            params.add(status);
        } else {
            // By default for public directory, show AVAILABLE and APPROVED items unless otherwise specified
            sql.append("AND i.status IN ('AVAILABLE', 'APPROVED', 'CLAIM_PENDING', 'RETURNED') ");
        }

        if (itemType != null && !itemType.isEmpty() && !"ALL".equalsIgnoreCase(itemType)) {
            sql.append("AND i.item_type = ? ");
            params.add(itemType.toUpperCase());
        }

        if (category != null && !category.isEmpty() && !"ALL".equalsIgnoreCase(category)) {
            sql.append("AND i.category = ? ");
            params.add(category);
        }

        if (location != null && !location.trim().isEmpty() && !"ALL".equalsIgnoreCase(location)) {
            sql.append("AND LOWER(i.location) LIKE ? ");
            params.add("%" + location.trim().toLowerCase() + "%");
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(i.item_name) LIKE ? OR LOWER(i.description) LIKE ?) ");
            String wild = "%" + keyword.trim().toLowerCase() + "%";
            params.add(wild);
            params.add(wild);
        }

        if (dateStr != null && !dateStr.trim().isEmpty()) {
            sql.append("AND i.item_date = ? ");
            params.add(java.sql.Date.valueOf(dateStr.trim()));
        }

        sql.append("ORDER BY i.item_date DESC, i.created_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToItem(rs));
                }
            }
        }
        return list;
    }

    public List<Item> getAllPending() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT i.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.department AS user_department " +
                     "FROM items i " +
                     "JOIN users u ON i.user_id = u.user_id " +
                     "WHERE i.status = 'PENDING' ORDER BY i.created_at ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }
        }
        return list;
    }

    public List<Item> getAllItems() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT i.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.department AS user_department " +
                     "FROM items i " +
                     "JOIN users u ON i.user_id = u.user_id " +
                     "ORDER BY i.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }
        }
        return list;
    }

    public int countByType(String itemType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE item_type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemType.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public int countUserReportsByType(int userId, String itemType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM items WHERE user_id = ? AND item_type = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, itemType.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public int countUserReturnedItems(int userId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT i.item_id) FROM items i " +
                     "LEFT JOIN claims c ON i.item_id = c.item_id " +
                     "WHERE i.status = 'RETURNED' AND (i.user_id = ? OR (c.user_id = ? AND c.claim_status = 'APPROVED'))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    private Item mapResultSetToItem(ResultSet rs) throws SQLException {
        Item item = new Item(
                rs.getInt("item_id"),
                rs.getInt("user_id"),
                rs.getString("item_name"),
                rs.getString("category"),
                rs.getString("item_type"),
                rs.getString("location"),
                rs.getDate("item_date"),
                rs.getString("description"),
                rs.getString("image_path"),
                rs.getString("status"),
                rs.getTimestamp("created_at")
        );
        try {
            item.setUserName(rs.getString("user_name"));
            item.setUserEmail(rs.getString("user_email"));
            item.setUserPhone(rs.getString("user_phone"));
            item.setUserDepartment(rs.getString("user_department"));
        } catch (SQLException ignored) {
            // Fields might not be in query if not joined
        }
        return item;
    }
}

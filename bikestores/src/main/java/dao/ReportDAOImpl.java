package dao;

import exception.DAOException;
import util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportDAOImpl implements ReportDAO {
    @Override
    public List<Map<String, Object>> getSalesByStore(String startDate, String endDate) throws DAOException {
        String sql =
                "SELECT " +
                        "    s.store_name, " +
                        "    COUNT(DISTINCT o.order_id) as total_orders, " +
                        "    COALESCE(SUM(oi.quantity * oi.list_price * (1 - oi.discount)), 0) as total_revenue " +
                        "FROM stores s " +
                        "LEFT JOIN orders o ON s.store_id = o.store_id " +
                        "LEFT JOIN order_items oi ON o.order_id = oi.order_id " +
                        "WHERE o.order_date BETWEEN ? AND ? " +
                        "GROUP BY s.store_id, s.store_name " +
                        "ORDER BY total_revenue DESC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, startDate);
            stmt.setString(2, endDate);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("store_name", rs.getString("store_name"));
                    row.put("total_orders", rs.getInt("total_orders"));
                    row.put("total_revenue", rs.getDouble("total_revenue"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get sales by store report.", e);
        }

        return results;
    }

    @Override
    public List<Map<String, Object>> getStockLevelsByStore(Integer storeId, Integer lowStockThreshold) throws DAOException {
        String sql =
                "SELECT " +
                        "    s.store_name, " +
                        "    p.product_name, " +
                        "    st.quantity, " +
                        "    CASE WHEN st.quantity <= ? THEN 'LOW STOCK' ELSE 'OK' END as stock_status " +
                        "FROM stocks st " +
                        "JOIN products p ON st.product_id = p.product_id " +
                        "JOIN stores s ON st.store_id = s.store_id " +
                        "WHERE (? IS NULL OR st.store_id = ?) " +
                        "ORDER BY st.quantity ASC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, lowStockThreshold != null ? lowStockThreshold : 10);
            stmt.setObject(2, storeId);
            stmt.setObject(3, storeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("store_name", rs.getString("store_name"));
                    row.put("product_name", rs.getString("product_name"));
                    row.put("quantity", rs.getInt("quantity"));
                    row.put("stock_status", rs.getString("stock_status"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get stock levels report.", e);
        }

        return results;
    }

    @Override
    public List<Map<String, Object>> getSalesByCategory(String month, String year, Integer categoryId) throws DAOException {
        String sql =
                "SELECT " +
                        "    c.category_name, " +
                        "    SUM(oi.quantity * oi.list_price * (1 - oi.discount)) as total_revenue, " +
                        "    SUM(oi.quantity) as total_quantity " +
                        "FROM order_items oi " +
                        "JOIN products p ON oi.product_id = p.product_id " +
                        "JOIN categories c ON p.category_id = c.category_id " +
                        "JOIN orders o ON oi.order_id = o.order_id " +
                        "WHERE (? IS NULL OR MONTH(o.order_date) = ?) " +
                        "  AND (? IS NULL OR YEAR(o.order_date) = ?) " +
                        "  AND (? IS NULL OR c.category_id = ?) " +
                        "GROUP BY c.category_id, c.category_name " +
                        "ORDER BY total_revenue DESC";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, month);
            stmt.setString(2, month);
            stmt.setString(3, year);
            stmt.setString(4, year);
            stmt.setObject(5, categoryId);
            stmt.setObject(6, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("category_name", rs.getString("category_name"));
                    row.put("total_revenue", rs.getDouble("total_revenue"));
                    row.put("total_quantity", rs.getInt("total_quantity"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get sales by category report.", e);
        }

        return results;
    }

    @Override
    public List<Map<String, Object>> getBestSellingProducts(Integer topN) throws DAOException {
        String sql =
                "SELECT " +
                        "    p.product_name, " +
                        "    SUM(oi.quantity) as total_quantity_sold, " +
                        "    SUM(oi.quantity * oi.list_price * (1 - oi.discount)) as total_revenue " +
                        "FROM order_items oi " +
                        "JOIN products p ON oi.product_id = p.product_id " +
                        "GROUP BY p.product_id, p.product_name " +
                        "ORDER BY total_quantity_sold DESC " +
                        "LIMIT ?";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, topN != null ? topN : 10);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("product_name", rs.getString("product_name"));
                    row.put("total_quantity_sold", rs.getInt("total_quantity_sold"));
                    row.put("total_revenue", rs.getDouble("total_revenue"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get best-selling products report.", e);
        }

        return results;
    }

    @Override
    public List<Map<String, Object>> getTopCustomers(String month, String year) throws DAOException {
        String sql =
                "SELECT " +
                        "    c.customer_id, " +
                        "    CONCAT(c.first_name, ' ', c.last_name) as customer_name, " +
                        "    c.email, " +
                        "    COUNT(DISTINCT o.order_id) as order_count, " +
                        "    SUM(oi.quantity * oi.list_price * (1 - oi.discount)) as total_spent " +
                        "FROM customers c " +
                        "JOIN orders o ON c.customer_id = o.customer_id " +
                        "JOIN order_items oi ON o.order_id = oi.order_id " +
                        "WHERE (? IS NULL OR MONTH(o.order_date) = ?) " +
                        "  AND (? IS NULL OR YEAR(o.order_date) = ?) " +
                        "GROUP BY c.customer_id, c.first_name, c.last_name, c.email " +
                        "ORDER BY total_spent DESC " +
                        "LIMIT 20";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, month);
            stmt.setString(2, month);
            stmt.setString(3, year);
            stmt.setString(4, year);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("customer_id", rs.getInt("customer_id"));
                    row.put("customer_name", rs.getString("customer_name"));
                    row.put("email", rs.getString("email"));
                    row.put("order_count", rs.getInt("order_count"));
                    row.put("total_spent", rs.getDouble("total_spent"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get top customers report.", e);
        }

        return results;
    }

    @Override
    public List<Map<String, Object>> getDailyMonthlyRevenue(String startDate, String endDate, String groupBy) throws DAOException {
        String dateFormat = "MONTH".equalsIgnoreCase(groupBy)
                ? "DATE_FORMAT(o.order_date, '%Y-%m')"
                : "DATE(o.order_date)";

        String sql =
                "SELECT " +
                        "    " + dateFormat + " as period, " +
                        "    COUNT(DISTINCT o.order_id) as order_count, " +
                        "    SUM(oi.quantity * oi.list_price * (1 - oi.discount)) as total_revenue " +
                        "FROM orders o " +
                        "JOIN order_items oi ON o.order_id = oi.order_id " +
                        "WHERE o.order_date BETWEEN ? AND ? " +
                        "GROUP BY period " +
                        "ORDER BY period";

        List<Map<String, Object>> results = new ArrayList<>();

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, startDate);
            stmt.setString(2, endDate);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("period", rs.getString("period"));
                    row.put("order_count", rs.getInt("order_count"));
                    row.put("total_revenue", rs.getDouble("total_revenue"));
                    results.add(row);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Failed to get daily/monthly revenue report.", e);
        }

        return results;
    }
}

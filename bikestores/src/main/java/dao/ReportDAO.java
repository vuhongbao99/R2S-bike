package dao;

import exception.DAOException;

import java.util.List;
import java.util.Map;

public interface ReportDAO {
    List<Map<String, Object>> getSalesByStore(String startDate, String endDate) throws DAOException;
    List<Map<String, Object>> getStockLevelsByStore(Integer storeId, Integer lowStockThreshold) throws DAOException;
    List<Map<String, Object>> getSalesByCategory(String month, String year, Integer categoryId) throws DAOException;
    List<Map<String, Object>> getBestSellingProducts(Integer topN) throws DAOException;
    List<Map<String, Object>> getTopCustomers(String month, String year) throws DAOException;
    List<Map<String, Object>> getDailyMonthlyRevenue(String startDate, String endDate, String groupBy) throws DAOException;

}

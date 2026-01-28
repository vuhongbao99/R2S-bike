package util;

public class Constants {
    public static final String BRAND_HEADER = String.format("%-10s | %-30s", "Brand ID", "Brand Name");
    public static final String BRAND_ROW_FORMAT = "%-10d | %-30s";

    // Report Module
    public static final String REPORT_SALES_HEADER = String.format("%-30s | %-15s | %-20s",
            "Store Name", "Total Orders", "Total Revenue ($)");

    public static final String REPORT_STOCK_HEADER = String.format("%-25s | %-35s | %-10s | %-12s",
            "Store Name", "Product Name", "Quantity", "Status");

    public static final String REPORT_CATEGORY_HEADER = String.format("%-30s | %-20s | %-15s",
            "Category Name", "Total Revenue ($)", "Total Quantity");

    public static final String REPORT_PRODUCT_HEADER = String.format("%-5s | %-40s | %-15s | %-20s",
            "Rank", "Product Name", "Qty Sold", "Total Revenue ($)");

    public static final String REPORT_CUSTOMER_HEADER = String.format("%-5s | %-30s | %-30s | %-12s | %-20s",
            "Rank", "Customer Name", "Email", "Orders", "Total Spent ($)");

    public static final String REPORT_REVENUE_HEADER = String.format("%-20s | %-15s | %-20s",
            "Period", "Total Orders", "Total Revenue ($)");
}
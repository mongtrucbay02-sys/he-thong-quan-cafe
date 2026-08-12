package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    // Đổi SERVER/USER/PASS nếu SQL Server trên máy bạn dùng thông tin khác.
    private static final String SERVER = "QUAAN\\SQLEXPRESS";
    private static final int PORT = 1433;
    private static final String DATABASE = "CafePOS";
    private static final String USER = "sa";
    private static final String PASS = "123456789";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy SQL Server JDBC Driver.", e);
        }

        String url = "jdbc:sqlserver://" + SERVER + ":" + PORT
                + ";databaseName=" + DATABASE
                + ";encrypt=true;trustServerCertificate=true;";

        return DriverManager.getConnection(url, USER, PASS);
    }
}

package controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {

    private Connection connection;

    public Connection connect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/persediaan_barang_apriori";
            connection = DriverManager.getConnection(url, "root", "");
            System.out.println("Connected.");
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Disconnected: " + e.getMessage());
        }
        return connection;
    }
}

package util;
 
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
 
/** Creates JDBC connections. Change the constants to match your MySQL setup. */
public final class DBConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/laundry_db";
    private static final String USER = "root";
    private static final String PASS = "12Nov112003))@";
 
    private DBConnection() { }
 
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}


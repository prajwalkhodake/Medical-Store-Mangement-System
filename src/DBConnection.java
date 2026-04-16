import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection connect() {

        Connection con = null;

        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/medical_store",
                    "root",
                    "prajwal0710"
            );
            java.sql.Statement st = con.createStatement();
            st.execute("CREATE TABLE IF NOT EXISTS staff (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(50) NOT NULL)");
                    
            try {
                st.execute("ALTER TABLE sales ADD COLUMN staff_username VARCHAR(50) DEFAULT 'Admin'");
            } catch (Exception ex) {
                // Ignore if column already exists
            }
        } catch (Exception e) {
            System.out.println("Database Connection Failed: " + e);
        }

        return con;
    }
}
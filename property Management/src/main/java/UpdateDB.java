import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class UpdateDB {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://127.0.0.1:3306/property_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root",
                ""
            );
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("UPDATE properties SET image_url='resources/images/aaa.png' WHERE type='APARTMENT'");
            stmt.executeUpdate("UPDATE properties SET image_url='resources/images/hhh.png' WHERE type='HOUSE'");
            stmt.executeUpdate("UPDATE properties SET image_url='resources/images/ccc.png' WHERE type='CONDO'");
            stmt.executeUpdate("UPDATE properties SET image_url='resources/images/ooo.png' WHERE type='OFFICE'");
            System.out.println("Images updated successfully!");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

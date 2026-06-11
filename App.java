import java.sql.Connection;
import java.sql.DriverManager;

public class App {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/db_koperasi"; 
        String user = "root";
        String password = ""; 

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Koneksi Database Berhasil! VSC siap dipakai ngoding!");
        } catch (Exception e) {
            System.out.println("Yah, koneksi gagal. Error: " + e.getMessage());
        }
    }
}
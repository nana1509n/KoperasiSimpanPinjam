import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        setTitle("Login - Koperasi Kosanka");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(245, 247, 250));

        JLabel lblTitle = new JLabel("KOPERASI KOSANKA");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(17, 28, 67)); 
        lblTitle.setBounds(85, 30, 250, 30);
        add(lblTitle);

        JLabel lblSubTitle = new JLabel("Silakan Login Admin");
        lblSubTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubTitle.setForeground(new Color(127, 140, 141)); 
        lblSubTitle.setBounds(135, 60, 150, 20);
        add(lblSubTitle);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setBounds(60, 110, 80, 20);
        add(lblUser);

        JTextField txtUser = new JTextField();
        txtUser.setBounds(60, 135, 260, 35); 
        add(txtUser);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setBounds(60, 180, 80, 20);
        add(lblPass);

        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(60, 205, 260, 35);
        add(txtPass);

        JButton btnLogin = new JButton("MASUK");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(67, 24, 255)); 
        btnLogin.setForeground(Color.WHITE); 
        btnLogin.setBounds(60, 260, 260, 40);
        add(btnLogin);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String user = txtUser.getText();
                String pass = new String(txtPass.getPassword());
                String url = "jdbc:mysql://localhost:3306/db_koperasi_vsc";

                try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                    String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, user);
                    pstmt.setString(2, pass);
                    ResultSet rs = pstmt.executeQuery();

                    if (rs.next()) {
                       
                        new DashboardFrame().setVisible(true);
                        dispose(); 
                    } else {
                        JOptionPane.showMessageDialog(null, "Username atau Password salah!", "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Gagal koneksi database!");
                }
            }
        });
    }

    public static void main(String[] args) {
        UIManager.put("Label.font", new Font("Segoe UI Emoji", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Segoe UI Emoji", Font.PLAIN, 14));
        UIManager.put("ComboBox.font", new Font("Segoe UI Emoji", Font.PLAIN, 14));
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

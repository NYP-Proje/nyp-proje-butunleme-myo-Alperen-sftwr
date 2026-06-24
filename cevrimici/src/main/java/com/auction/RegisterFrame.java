package com.auction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {
    private JTextField txtFullName;
    private JTextField txtEmail;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnRegister;
    private JButton btnBack;

    public RegisterFrame() {

        setTitle("Alcera Online Açık Arttırma - Kayıt Ol");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));


        JPanel titlePanel = new JPanel();
        JLabel lblTitle = new JLabel("Yeni Hesap Oluştur");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);


        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(4, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        formPanel.add(new JLabel("Ad Soyad:"));
        txtFullName = new JTextField();
        formPanel.add(txtFullName);

        formPanel.add(new JLabel("E-posta:"));
        txtEmail = new JTextField();
        formPanel.add(txtEmail);

        formPanel.add(new JLabel("Kullanıcı Adı:"));
        txtUsername = new JTextField();
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("Şifre:"));
        txtPassword = new JPasswordField();
        formPanel.add(txtPassword);

        add(formPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel();
        btnRegister = new JButton("Kayıt Ol");
        btnBack = new JButton("Geri Dön");

        buttonPanel.add(btnRegister);
        buttonPanel.add(btnBack);
        add(buttonPanel, BorderLayout.SOUTH);




        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RegisterFrame.this.setVisible(false);
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });


        btnRegister.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String fullName = txtFullName.getText();
                String email = txtEmail.getText();
                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());


                if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(RegisterFrame.this,
                            "Lütfen tüm alanları doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }


                try (Connection conn = DatabaseConnection.getConnection()) {
                    String query = "INSERT INTO users (username, password, email, full_name) VALUES (?, ?, ?, ?)";

                    try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                        pstmt.setString(1, username);
                        pstmt.setString(2, password);
                        pstmt.setString(3, email);
                        pstmt.setString(4, fullName);

                        int rowsInserted = pstmt.executeUpdate();
                        if (rowsInserted > 0) {
                            JOptionPane.showMessageDialog(RegisterFrame.this,
                                    "Kayıt başarıyla tamamlandı", "Başarılı", JOptionPane.INFORMATION_MESSAGE);

                            // Kayıt başarılı olunca giriş ekranına geri yönlendir
                            RegisterFrame.this.setVisible(false);
                            LoginFrame loginFrame = new LoginFrame();
                            loginFrame.setVisible(true);
                        }
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(RegisterFrame.this,
                            "Veritabanı hata" + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
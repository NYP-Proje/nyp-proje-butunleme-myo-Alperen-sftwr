package com.auction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;

    public LoginFrame() {

        setTitle("Alcera Online Açık Arttırma Sistemi - Giriş");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));


        JPanel titlePanel = new JPanel();
        JLabel titleLabel = new JLabel("Hoş Geldiniz");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);


        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel userLabel = new JLabel("Kullanıcı Adı:");
        usernameField = new JTextField();

        JLabel passLabel = new JLabel("Şifre:");
        passwordField = new JPasswordField();

        formPanel.add(userLabel);
        formPanel.add(usernameField);
        formPanel.add(passLabel);
        formPanel.add(passwordField);

        add(formPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel();
        loginButton = new JButton("Giriş Yap");
        registerButton = new JButton("Kayıt Ol");

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        add(buttonPanel, BorderLayout.SOUTH);




        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                LoginFrame.this.setVisible(false);
                RegisterFrame registerFrame = new RegisterFrame();
                registerFrame.setVisible(true);
            }
        });


        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());


                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Lütfen kullanıcı adı ve şifre alanlarını doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }


                String query = "SELECT * FROM users WHERE username = ? AND password = ?";

                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(query)) {

                    pstmt.setString(1, username);
                    pstmt.setString(2, password);

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {

                            String fullName = rs.getString("full_name");
                            JOptionPane.showMessageDialog(LoginFrame.this,
                                    "Giriş Başarılı! Hoş geldin, " + fullName, "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                            LoginFrame.this.setVisible(false);
                            DashboardFrame dashboard = new DashboardFrame();
                            dashboard.setVisible(true);


                        } else {

                            JOptionPane.showMessageDialog(LoginFrame.this,
                                    "Kullanıcı adı veya şifre hatalı!", "Hata", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Veritabanı bağlantı hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
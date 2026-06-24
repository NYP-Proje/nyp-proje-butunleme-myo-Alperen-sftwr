package com.auction;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AddItemFrame extends JFrame {
    private JTextField txtItemName;
    private JTextArea txtDescription;
    private JTextField txtPrice;
    private JTextField txtDuration;
    private JButton btnSave;
    private JButton btnCancel;
    private DashboardFrame parentDashboard;

    public AddItemFrame(DashboardFrame dashboard) {
        this.parentDashboard = dashboard;

        setTitle("Yeni Açık Arttırma Ürünü Ekle");
        setSize(400, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Sadece bu pencereyi kapatır, ana programı kapatmaz
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));


        JPanel titlePanel = new JPanel();
        JLabel lblTitle = new JLabel("Yeni Ürün Bilgileri");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        titlePanel.add(lblTitle);
        add(titlePanel, BorderLayout.NORTH);


        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);


        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Ürün Adı:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtItemName = new JTextField();
        formPanel.add(txtItemName, gbc);


        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Başlangıç Fiyatı ($):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPrice = new JTextField();
        formPanel.add(txtPrice, gbc);


        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Açık Arttırma Süresi (Dk):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDuration = new JTextField("10");
        formPanel.add(txtDuration, gbc);


        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Açıklama:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        txtDescription = new JTextArea(4, 20);
        txtDescription.setLineWrap(true); // Satır sonuna gelince alta geçsin
        formPanel.add(new JScrollPane(txtDescription), gbc);

        add(formPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnSave = new JButton("Ürünü Yayınla");
        btnCancel = new JButton("İptal");
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);



        // İptal Butonu
        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });


        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = txtItemName.getText().trim();
                String desc = txtDescription.getText().trim();
                String priceStr = txtPrice.getText().trim();
                String durationStr = txtDuration.getText().trim();


                if (name.isEmpty() || priceStr.isEmpty() || durationStr.isEmpty()) {
                    JOptionPane.showMessageDialog(AddItemFrame.this,
                            "Lütfen gerekli alanları (Ad, Fiyat, Süre) doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    double price = Double.parseDouble(priceStr);
                    int minutes = Integer.parseInt(durationStr);


                    LocalDateTime endTime = LocalDateTime.now().plusMinutes(minutes);
                    Timestamp sqlEndTime = Timestamp.valueOf(endTime);


                    try (Connection conn = DatabaseConnection.getConnection()) {
                        String query = "INSERT INTO auction_items (item_name, description, current_price, end_date) VALUES (?, ?, ?, ?)";
                        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                            pstmt.setString(1, name);
                            pstmt.setString(2, desc);
                            pstmt.setDouble(3, price);
                            pstmt.setTimestamp(4, sqlEndTime);

                            int rowsInserted = pstmt.executeUpdate();
                            if (rowsInserted > 0) {
                                JOptionPane.showMessageDialog(AddItemFrame.this,
                                        "Ürün başarıyla açık arttırmaya eklendi!", "Başarılı", JOptionPane.INFORMATION_MESSAGE);


                                dispose(); // Pencereyi kapat
                            }
                        }
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(AddItemFrame.this,
                            "Fiyat ve Süre alanlarına sadece sayı girmelisiniz!", "Hata", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(AddItemFrame.this,
                            "Veritabanına kaydedilirken hata oluştu: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
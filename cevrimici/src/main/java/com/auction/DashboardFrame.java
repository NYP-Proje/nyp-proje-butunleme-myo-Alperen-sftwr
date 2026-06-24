package com.auction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardFrame extends JFrame {
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JTextField bidField;
    private JButton placeBidButton;
    private JButton refreshButton;
    private JButton addProductButton;

    public DashboardFrame() {
        setTitle("Alcera Online Açık Arttırma Paneli");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Aktif Açık Arttırmalar");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        // ÜST BUTON PANELİ (Ürün Ekle ve Listeyi Yenile Yan Yana)
        JPanel rightButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addProductButton = new JButton("➕ Ürün Ekle");
        refreshButton = new JButton("Listeyi Yenile");

        rightButtonsPanel.add(addProductButton);
        rightButtonsPanel.add(refreshButton);
        topPanel.add(rightButtonsPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        String[] columnNames = {"ID", "Ürün Adı", "Açıklama", "Mevcut Fiyat", "Kapanış Tarihi"};
        tableModel = new DefaultTableModel(columnNames, 0);
        itemTable = new JTable(tableModel);
        add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new FlowLayout());

        bottomPanel.add(new JLabel("Teklif Miktarı ($):"));
        bidField = new JTextField(10);
        bottomPanel.add(bidField);

        placeBidButton = new JButton("Teklif Ver");
        bottomPanel.add(placeBidButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- BUTON AKSİYONLARI ---

        // "Ürün Ekle" Buton Eylemi
        addProductButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                AddItemFrame addItemFrame = new AddItemFrame(DashboardFrame.this);
                addItemFrame.setVisible(true);
            }
        });

        // "Listeyi Yenile" Buton Eylemi
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadAuctionItems();
            }
        });

        // "Teklif Ver" Buton Eylemi
        placeBidButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = itemTable.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(DashboardFrame.this,
                            "Lütfen teklif vermek için tablodan bir ürün seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String bidText = bidField.getText().trim();
                if (bidText.isEmpty()) {
                    JOptionPane.showMessageDialog(DashboardFrame.this,
                            "Lütfen bir teklif miktarı girin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    double newBid = Double.parseDouble(bidText);
                    int itemId = (int) itemTable.getValueAt(selectedRow, 0);
                    double currentPrice = (double) itemTable.getValueAt(selectedRow, 3);

                    if (newBid <= currentPrice) {
                        JOptionPane.showMessageDialog(DashboardFrame.this,
                                "Yeni teklif mevcut fiyattan yüksek olmalıdır!", "Hata", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    updateBid(itemId, newBid);

                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(DashboardFrame.this,
                            "Lütfen geçerli bir sayı girin!", "Hata", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        loadAuctionItems();
    }

    // Veritabanından Ürünleri Tabloya Yükleyen Güvenli Metot
    public void loadAuctionItems() {
        tableModel.setRowCount(0);
        String query = "SELECT id, item_name, description, current_price, end_date FROM auction_items";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("item_name");
                String desc = rs.getString("description");
                double price = rs.getDouble("current_price");

                String endDate = "Belirtilmedi";
                java.sql.Timestamp timestamp = rs.getTimestamp("end_date");
                if (timestamp != null) {
                    endDate = timestamp.toString();
                }

                tableModel.addRow(new Object[]{id, name, desc, price, endDate});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Teklif Güncelleme Metodu
    private void updateBid(int itemId, double newBid) {
        String query = "UPDATE auction_items SET current_price = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setDouble(1, newBid);
            pstmt.setInt(2, itemId);

            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                JOptionPane.showMessageDialog(this,
                        "Teklifiniz başarıyla kabul edildi", "Başarılı", JOptionPane.INFORMATION_MESSAGE);
                bidField.setText("");
                loadAuctionItems();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Veritabanı güncellenirken hata oluştu", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
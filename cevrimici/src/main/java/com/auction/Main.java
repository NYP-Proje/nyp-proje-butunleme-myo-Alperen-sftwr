package com.auction;

import javax.swing.SwingUtilities;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {


        System.out.println(" Alcera Online Açık Arttırma Sistemi Başlatılıyor...");



        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                System.out.println("✅ Bağlantı Başarılı: XAMPP MySQL veritabanına sorunsuz bağlandık.");
            }
        } catch (SQLException e) {
            System.out.println(" Veritabanı Hatası: XAMPP üzerinde 'auction_db' veritabanına bağlanılamadı!");
            System.out.println("Lütfen XAMPP Control Panel'den MySQL'in açık olduğundan emin olun.");
            e.printStackTrace();
        }


        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {

                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                System.out.println("🖥️ Giriş ekranı standart Swing temasıyla başarıyla yüklendi.");
            }
        });
    }
}
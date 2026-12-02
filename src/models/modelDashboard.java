/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author ASUS
 */
public class modelDashboard {
    
    private int saldo, pemasukanBlnIni, pengeluaranBlnIni, totalTunggakan;

    public int getSaldo() {
        return saldo;
    }

    public int getPemasukanBlnIni() {
        return pemasukanBlnIni;
    }

    public int getPengeluaranBlnIni() {
        return pengeluaranBlnIni;
    }

    public int getTotalTunggakan() {
        return totalTunggakan;
    }
    
    public void loadSemua() {
        try (Connection conn = koneksi.getConnection(); CallableStatement cs = conn.prepareCall("{CALL sp_dashboard()}"); ResultSet rs = cs.executeQuery()) {
            if (rs.next()) {
                saldo = rs.getInt("total_saldo");
                pemasukanBlnIni = rs.getInt("pemasukan_bulan_ini");
                pengeluaranBlnIni = rs.getInt("pengeluaran_bulan_ini");
                totalTunggakan = rs.getInt("total_tunggakan");
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat ringkasan: " + e.getMessage());
        }
    }
}

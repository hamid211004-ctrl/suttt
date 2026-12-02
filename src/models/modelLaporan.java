/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class modelLaporan {

    private int pemasukanPeriode, pengeluaranPeriode, saldoPeriode;
    private String tanggal, jenis, keterangan;
    private int jumlah;

    public modelLaporan(){
        
    }
    
    public modelLaporan(String tanggal, String jenis, String keterangan, int jumlah) {
        this.tanggal = tanggal;
        this.jenis = jenis;
        this.keterangan = keterangan;
        this.jumlah = jumlah;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public int getPemasukanPeriode() {
        return pemasukanPeriode;
    }

    public int getPengeluaranPeriode() {
        return pengeluaranPeriode;
    }

    public int getSaldoPeriode() {
        return saldoPeriode;
    }
    
    public int totalSaldo() {
        String sql = "SELECT fn_saldo()";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil total saldo" + e.getMessage());
        }
        return 0;
    }

    //load kartu awal
    public void loadSemua() {
        try (Connection conn = koneksi.getConnection(); CallableStatement cs = conn.prepareCall("{CALL sp_ringkasan_semua()}"); ResultSet rs = cs.executeQuery()) {
            if (rs.next()) {
                pemasukanPeriode = rs.getInt("total_pemasukan");
                pengeluaranPeriode = rs.getInt("total_pengeluaran");
                saldoPeriode = rs.getInt("saldo_akhir");
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat ringkasan: " + e.getMessage());
        }
    }
    
    //load card sesuai filter
    public void loadPeriode(java.sql.Date dari, java.sql.Date sampai, String jenis) {
        try (Connection conn = koneksi.getConnection(); CallableStatement cs = conn.prepareCall("{CALL sp_ringkasan_laporan(?, ?, ?)}")) {

            cs.setDate(1, dari);
            cs.setDate(2, sampai);
            cs.setString(3, jenis);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    pemasukanPeriode = rs.getInt("total_pemasukan");
                    pengeluaranPeriode = rs.getInt("total_pengeluaran");
                    saldoPeriode = rs.getInt("saldo_akhir");
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat ringkasan laporan: " + e.getMessage());
        }
    }

    //load tabel awal
    public List<modelLaporan> tampilsemua() {
        List<modelLaporan> daftar = new ArrayList<>();
        String sql = "SELECT * FROM v_laporan_transaksi ORDER BY tanggal DESC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new modelLaporan(
                        rs.getString("tanggal"),
                        rs.getString("jenis"),
                        rs.getString("keterangan"),
                        rs.getInt("jumlah")));
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat rincian: " + e.getMessage());
        }
        return daftar;
    }

    //load tabel sesuai filter
    public List<modelLaporan> tampilFilter(java.sql.Date dari, java.sql.Date sampai, String jenis) {
        List<modelLaporan> daftar = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT tanggal, jenis, keterangan, jumlah FROM v_laporan_transaksi "
                + "WHERE tanggal >= ? AND tanggal < DATE_ADD(?, INTERVAL 1 DAY)");
        boolean semua = (jenis == null || jenis.equals("Semua"));
        if (!semua) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY tanggal DESC");

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, dari);
            ps.setDate(2, sampai);
            if (!semua) {
                ps.setString(3, jenis);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelLaporan(
                            rs.getString("tanggal"),
                            rs.getString("jenis"),
                            rs.getString("keterangan"),
                            rs.getInt("jumlah")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat rincian: " + e.getMessage());
        }
        return daftar;
    }

}

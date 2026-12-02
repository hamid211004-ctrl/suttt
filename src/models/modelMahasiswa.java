/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class modelMahasiswa {

    private String nim, namaMahasiswa;

    public modelMahasiswa(String nim, String namaMahasiswa) {
        this.nim = nim;
        this.namaMahasiswa = namaMahasiswa;
    }

    public modelMahasiswa() {
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }
    
    @Override
    public String toString(){
        return namaMahasiswa;
    }

    //CRUD
    //Tambah
    public boolean tambah() {
        String sql = "INSERT INTO mahasiswa "
                + "(nim, nama) "
                + "VALUES (?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nim);
            ps.setString(2, namaMahasiswa);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    //ubah
    public boolean ubah() {
        String sql = "UPDATE mahasiswa SET "
                + "nama = ? "
                + "WHERE nim = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaMahasiswa);
            ps.setString(2, nim);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }

    }

    //Hapus
    public boolean hapus() {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nim);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }

    }

    //untuk menampilkan
    public List<modelMahasiswa> tampilsemua() {
        List<modelMahasiswa> daftar = new ArrayList<>();

        String sql = "SELECT * FROM mahasiswa ORDER BY nama ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelMahasiswa mahasiswa = new modelMahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama")
                );

                daftar.add(mahasiswa);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan mahasiswa: " + e.getMessage());
        }

        return daftar;
    }

    public List<modelMahasiswa> cariKata(String kata) {
        List<modelMahasiswa> daftar = new ArrayList<>();

        String sql = "SELECT nim, nama FROM mahasiswa "
                + "WHERE MATCH(nama) AGAINST(? IN BOOLEAN MODE) ORDER BY nama";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kata);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelMahasiswa(rs.getString("nim"), rs.getString("nama")));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal mencari kata: " + e.getMessage());
        }
        return daftar;
    }
    
    public List<modelMahasiswa> itemCombo(java.sql.Date awal, java.sql.Date akhir) {
        List<modelMahasiswa> daftar = new ArrayList<>();
        String sql = "SELECT m.nim, m.nama, COALESCE(SUM(p.jumlah_bayar), 0) AS total "
                + "FROM mahasiswa m "
                + "LEFT JOIN pembayaran_kas p ON p.nim = m.nim "
                + "AND p.tanggal >= ? AND p.tanggal < ? "
                + "GROUP BY m.nim, m.nama ORDER BY m.nama";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, awal);
            ps.setDate(2, akhir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int total = rs.getInt("total");
                    String status = total >= 10000 ? "Lunas" : (total > 0 ? "Cicil" : "Belum bayar");
                    daftar.add(new modelMahasiswa(rs.getString("nim"),
                            rs.getString("nama") + " - " + status));
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat combo: " + e.getMessage());
        }
        return daftar;
    }
}

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author ASUS
 */
public class modelPembayaranKas {

    private String idPembayaran, tanggal, status, idPengguna, nim;
    private String namaMahasiswa, namaPengguna;
    private int jumlahBayar;
    private int sudahBayar, totalMahasiswa, belumBayar, terkumpul, tunggakan;

    public modelPembayaranKas(String idPembayaran, String tanggal, String nim, int jumlahBayar, String status, String idPengguna) {
        this.idPembayaran = idPembayaran;
        this.tanggal = tanggal;
        this.status = status;
        this.idPengguna = idPengguna;
        this.nim = nim;
        this.jumlahBayar = jumlahBayar;
    }

    public modelPembayaranKas() {
    }

    public String getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran() {
        this.idPembayaran = UUID.randomUUID().toString();
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public int getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(int jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    //CRUD
    //Tambah
    public boolean tambah() {
        String sql = "INSERT INTO pembayaran_kas "
                + "(id_pembayaran, tanggal, nim, jumlah_bayar, status, id_Pengguna) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPembayaran);
            ps.setString(2, tanggal);
            ps.setString(3, nim);
            ps.setInt(4, jumlahBayar);
            ps.setString(5, status);
            ps.setString(6, idPengguna);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    //ubah
    public boolean ubah() {
        String sql = "UPDATE pembayaran_kas SET "
                + "tanggal = ?, nim = ?, jumlah_bayar = ?, status = ?, id_pengguna = ? "
                + "WHERE id_pembayaran = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tanggal);
            ps.setString(2, nim);
            ps.setInt(3, jumlahBayar);
            ps.setString(4, status);
            ps.setString(5, idPengguna);
            ps.setString(6, idPembayaran);

            int hasil = ps.executeUpdate();

            System.out.println("ID Pembayaran: " + idPembayaran);
            System.out.println("Jumlah data yang diubah: " + hasil);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

    }

    //Hapus
    public boolean hapus() {
        String sql = "DELETE FROM pembayaran_kas WHERE id_pembayaran = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPembayaran);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }

    }

    //untuk menampilkan
    public List<modelPembayaranKas> tampilsemua(int bulan, int tahun) {
        List<modelPembayaranKas> daftar = new ArrayList<>();

        LocalDate awal = LocalDate.of(tahun, bulan, 1);
        LocalDate akhir = awal.plusMonths(1);

        String sql = "SELECT p.id_pembayaran, p.tanggal, p.nim, m.nama, "
                + "p.jumlah_bayar, p.status, p.id_pengguna, u.nama_pengguna "
                + "FROM pembayaran_kas p "
                + "JOIN mahasiswa m ON m.nim = p.nim "
                + "JOIN pengguna u ON u.id_pengguna = p.id_pengguna "
                + "WHERE p.tanggal >= ? AND p.tanggal < ? "
                + "ORDER BY p.tanggal DESC";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(awal));
            ps.setDate(2, java.sql.Date.valueOf(akhir));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modelPembayaranKas p = new modelPembayaranKas(
                            rs.getString("id_pembayaran"),
                            rs.getString("tanggal"),
                            rs.getString("nim"),
                            rs.getInt("jumlah_bayar"),
                            rs.getString("status"),
                            null);
                    p.setNamaMahasiswa(rs.getString("nama"));
                    p.setNamaPengguna(rs.getString("nama_pengguna"));
                    daftar.add(p);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data pembayaran kas: " + e.getMessage());
        }
        return daftar;
    }

    public int getTotalBayar(String nim, int bulan, int tahun) {
        int total = 0;

        String sql = "SELECT COALESCE(SUM(jumlah_bayar), 0) AS total "
                + "FROM pembayaran_kas "
                + "WHERE nim = ? "
                + "AND MONTH(tanggal) = ? "
                + "AND YEAR(tanggal) = ?";

        try (Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            ps.setInt(2, bulan);
            ps.setInt(3, tahun);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return total;
    }

    public int getTarifKas() {
        int tarif = 0;

        String sql = "SELECT fn_tarif_kas() AS tarif";

        try (
                Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                tarif = rs.getInt("tarif");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tarif;
    }

    //load combo box mahasiswa
    public List<modelMahasiswa> getMahasiswaBelumBayar(int bulan, int tahun) {
        List<modelMahasiswa> daftar = new ArrayList<>();

        String sql = "SELECT m.nim, m.nama "
                + "FROM mahasiswa m "
                + "LEFT JOIN ("
                + "SELECT nim, SUM(jumlah_bayar) AS total_bayar "
                + "FROM pembayaran_kas "
                + "WHERE MONTH(tanggal) = ? "
                + "AND YEAR(tanggal) = ? "
                + "GROUP BY nim "
                + ") p ON p.nim = m.nim "
                + "WHERE COALESCE(p.total_bayar, 0) < fn_tarif_kas() "
                + "ORDER BY m.nama ASC";

        try (
                Connection conn = koneksi.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bulan);
            ps.setInt(2, tahun);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new modelMahasiswa(
                            rs.getString("nim"),
                            rs.getString("nama")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    public int getSudahBayar() {
        return sudahBayar;
    }

    public int getTotalMahasiswa() {
        return totalMahasiswa;
    }

    public int getBelumBayar() {
        return belumBayar;
    }

    public int getTerkumpul() {
        return terkumpul;
    }

    public int getTunggakan() {
        return tunggakan;
    }

    public void setTunggakan(int tunggakan) {
        this.tunggakan = tunggakan;
    }

    public void loadRingkasan(int bulan, int tahun) {
        try (Connection conn = koneksi.getConnection(); CallableStatement cs = conn.prepareCall("{CALL sp_ringkasan_kas(?, ?)}")) {

            cs.setInt(1, bulan);
            cs.setInt(2, tahun);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    sudahBayar = rs.getInt("sudah_bayar");
                    belumBayar = rs.getInt("belum_bayar");
                    totalMahasiswa = rs.getInt("total_mhs");
                    terkumpul = rs.getInt("terkumpul");
                    tunggakan = rs.getInt("tunggakan");
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat ringkasan: " + e.getMessage());
        }
    }

    public List<modelPembayaranKas> getDaftarTunggakanPeriode(int bulan, int tahun) {
        List<modelPembayaranKas> daftar = new ArrayList<>();

        try (Connection conn = koneksi.getConnection(); CallableStatement cs = conn.prepareCall("{CALL sp_daftar_tunggakan_periode(?, ?)}")) {

            cs.setInt(1, bulan);
            cs.setInt(2, tahun);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    modelPembayaranKas t = new modelPembayaranKas();
                    t.setNim(rs.getString("nim"));
                    t.setNamaMahasiswa(rs.getString("nama"));
                    t.setJumlahBayar(rs.getInt("terbayar"));
                    t.setTunggakan(rs.getInt("tunggakan"));
                    daftar.add(t);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat tunggakan periode: " + e.getMessage());
        }
        return daftar;
    }

}

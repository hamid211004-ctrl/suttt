/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author ASUS
 */
public class modelPengeluaran {

    private String idPengeluaran, tanggal, keterangan, idPengguna;
    private int nominal;
    private String pesanError = "";

    public modelPengeluaran(String idPengeluaran, String tanggal, String idPengguna, int nominal, String keterangan) {
        this.idPengeluaran = idPengeluaran;
        this.tanggal = tanggal;
        this.keterangan = keterangan;
        this.idPengguna = idPengguna;
        this.nominal = nominal;
    }

    public modelPengeluaran() {
    }

    public String getIdPengeluaran() {
        return idPengeluaran;
    }

    public void setIdPengeluaran() {
        this.idPengeluaran = UUID.randomUUID().toString();
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(String idPengguna) {
        this.idPengguna = idPengguna;
    }

    public int getNominal() {
        return nominal;
    }

    public void setNominal(int nominal) {
        this.nominal = nominal;
    }

    public String getPesanError() {
        return pesanError;
    }

    //CRUD
    public boolean tambah() {
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);                       // mulai transaction

            try (Statement st = conn.createStatement()) {
                st.execute("LOCK TABLES pengeluaran WRITE, "
                        + "pemasukan READ, pembayaran_kas READ");
            }

            // cek saldo
            long saldo = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT fn_saldo()"); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    saldo = rs.getLong(1);
                }
            }

            if (nominal > saldo) {
                conn.rollback();
                pesanError = "Saldo tidak cukup. Saldo saat ini: Rp "
                        + String.format("%,d", saldo).replace(',', '.');
                return false;
            }

            // simpan
            String sql = "INSERT INTO pengeluaran "
                    + "(id_pengeluaran, tanggal, id_pengguna, nominal, keterangan) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idPengeluaran);
                ps.setString(2, tanggal);
                ps.setString(3, idPengguna);
                ps.setInt(4, nominal);
                ps.setString(5, keterangan);
                ps.executeUpdate();
            }

            conn.commit();                                   // commit dulu
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            pesanError = "Gagal menyimpan: " + e.getMessage();
            return false;

        } finally {
            if (conn != null) {
                try (Statement st = conn.createStatement()) {
                    st.execute("UNLOCK TABLES");             // lepas kunci setelah commit/rollback
                } catch (SQLException e) {
                }
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    public boolean ubah() {
        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);                       // mulai transaction

            try (Statement st = conn.createStatement()) {
                st.execute("LOCK TABLES pengeluaran WRITE, "
                        + "pemasukan READ, pembayaran_kas READ");
            }

            // ambil nominal lama
            long nominalLama = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT nominal FROM pengeluaran WHERE id_pengeluaran = ?")) {
                ps.setString(1, idPengeluaran);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        pesanError = "Data tidak ditemukan";
                        return false;
                    }
                    nominalLama = rs.getLong(1);
                }
            }

            // saldo tersedia = saldo sekarang + nominal lama
            long saldo = 0;
            try (PreparedStatement ps = conn.prepareStatement("SELECT fn_saldo()"); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    saldo = rs.getLong(1);
                }
            }
            long tersedia = saldo + nominalLama;

            if (nominal > tersedia) {
                conn.rollback();
                pesanError = "Saldo tidak cukup. Saldo tersedia: Rp "
                        + String.format("%,d", tersedia).replace(',', '.');
                return false;
            }

            // update
            String sql = "UPDATE pengeluaran SET tanggal = ?, nominal = ?, keterangan = ? "
                    + "WHERE id_pengeluaran = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tanggal);
                ps.setInt(2, nominal);
                ps.setString(3, keterangan);
                ps.setString(4, idPengeluaran);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
            }
            pesanError = "Gagal mengubah: " + e.getMessage();
            return false;

        } finally {
            if (conn != null) {
                try (Statement st = conn.createStatement()) {
                    st.execute("UNLOCK TABLES");
                } catch (SQLException e) {
                }
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                }
            }
        }
    }

    //Hapus
    public boolean hapus() {
        String sql = "DELETE FROM pengeluaran WHERE id_pengeluaran = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengeluaran);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }

    }

    //untuk menampilkan   
    public List<modelPengeluaran> tampilsemua() {
        List<modelPengeluaran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM v_pengeluaran ORDER BY tanggal DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelPengeluaran pengeluaran = new modelPengeluaran(
                        rs.getString("id_pengeluaran"),
                        rs.getString("tanggal"),
                        rs.getString("nama_pengguna"),
                        rs.getInt("nominal"),
                        rs.getString("keterangan")
                );

                daftar.add(pengeluaran);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data pengeluaran: " + e.getMessage());
        }

        return daftar;
    }
    
    public int totalPengeluaran() {
        String sql = "SELECT fn_total_pengeluaran()";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil total pengeluaran" + e.getMessage());
        }
        return 0;
    }

}

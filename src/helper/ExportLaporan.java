/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helper;

import java.awt.Component;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import models.modelLaporan;
import models.modelPembayaranKas;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

/**
 *
 * @author ASUS
 */
public class ExportLaporan {

    // Compile file .jrxml lalu isi dengan parameter dan data
    private static JasperPrint isiLaporan(String lokasiJrxml,
            Map<String, Object> parameter, List<?> data) throws Exception {
        try (InputStream in = ExportLaporan.class.getResourceAsStream(lokasiJrxml)) {
            if (in == null) {
                throw new Exception("File template tidak ditemukan: " + lokasiJrxml);
            }
            JasperReport report = JasperCompileManager.compileReport(in);
            return JasperFillManager.fillReport(report, parameter,
                    new JRBeanCollectionDataSource(data));
        }
    }

    // Dialog "Simpan sebagai"
    private static File pilihFile(Component parent, String ext,
            String deskripsi, String namaDefault) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter(deskripsi, ext));
        fc.setSelectedFile(new File(namaDefault + "." + ext));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ext)) {
            f = new File(f.getParentFile(), f.getName() + "." + ext);
        }
        if (f.exists() && JOptionPane.showConfirmDialog(parent,
                "File sudah ada. Timpa?", "Konfirmasi",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return f;
    }

    private static void simpanPdf(Component parent, JasperPrint print,
            String namaDefault) throws Exception {
        File f = pilihFile(parent, "pdf", "File PDF (*.pdf)", namaDefault);
        if (f == null) {
            return;
        }
        JasperExportManager.exportReportToPdfFile(print, f.getAbsolutePath());
        JOptionPane.showMessageDialog(parent, "PDF berhasil disimpan:\n" + f);
    }

    private static void simpanExcel(Component parent, JasperPrint print,
            String namaDefault) throws Exception {
        File f = pilihFile(parent, "xlsx", "File Excel (*.xlsx)", namaDefault);
        if (f == null) {
            return;
        }
        JRXlsxExporter ex = new JRXlsxExporter();
        ex.setExporterInput(new SimpleExporterInput(print));
        ex.setExporterOutput(new SimpleOutputStreamExporterOutput(f));
        SimpleXlsxReportConfiguration cfg = new SimpleXlsxReportConfiguration();
        cfg.setOnePagePerSheet(false);
        cfg.setDetectCellType(true);
        cfg.setRemoveEmptySpaceBetweenRows(true);
        cfg.setWhitePageBackground(false);
        ex.setConfiguration(cfg);
        ex.exportReport();
        JOptionPane.showMessageDialog(parent, "Excel berhasil disimpan:\n" + f);
    }

    // =====================================================
    // LAPORAN TRANSAKSI (pemasukan, kas, pengeluaran)
    // =====================================================
    // dari/sampai null = tanpa filter tanggal (cetak keseluruhan)
    private static JasperPrint siapkan(java.sql.Date dari, java.sql.Date sampai,
            String jenis, String namaBendahara) throws Exception {

        boolean tanpaTanggal = (dari == null || sampai == null);

        modelLaporan m = new modelLaporan();
        List<modelLaporan> data;
        if (tanpaTanggal) {
            data = m.tampilsemua();
            m.loadSemua();
            jenis = "Semua";
        } else {
            data = m.tampilFilter(dari, sampai, jenis);
            m.loadPeriode(dari, sampai, jenis);
        }
        if (data.isEmpty()) {
            return null;
        }
        // CATATAN: jangan panggil m.loadPeriode(...) lagi di sini. Kalau tanggal
        // kosong, ia akan menimpa hasil loadSemua() dengan nilai yang salah.

        Locale id = new Locale("id", "ID");
        SimpleDateFormat fmt = new SimpleDateFormat("dd MMMM yyyy", id);

        Map<String, Object> p = new HashMap<>();
        p.put("P_PERIODE", tanpaTanggal ? "Keseluruhan"
                : fmt.format(dari) + " s/d " + fmt.format(sampai));
        p.put("P_JENIS", jenis);
        p.put("P_PEMASUKAN", m.getPemasukanPeriode());
        p.put("P_PENGELUARAN", m.getPengeluaranPeriode());
        p.put("P_SALDO", m.getSaldoPeriode());
        p.put("P_TGL_CETAK", fmt.format(new java.util.Date()));
        p.put("P_BENDAHARA", namaBendahara);
        p.put(JRParameter.REPORT_LOCALE, id);   // angka jadi 10.000

        return isiLaporan("/laporan/laporanSikas.jrxml", p, data);
    }

    public static void exportPdf(Component parent, java.sql.Date dari,
            java.sql.Date sampai, String jenis, String bendahara) {
        try {
            JasperPrint print = siapkan(dari, sampai, jenis, bendahara);
            if (print == null) {
                JOptionPane.showMessageDialog(parent, "Tidak ada data pada filter ini.");
                return;
            }
            simpanPdf(parent, print, "laporan_kas");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Gagal export PDF: " + e.getMessage());
        }
    }

    public static void exportExcel(Component parent, java.sql.Date dari,
            java.sql.Date sampai, String jenis, String bendahara) {
        try {
            JasperPrint print = siapkan(dari, sampai, jenis, bendahara);
            if (print == null) {
                JOptionPane.showMessageDialog(parent, "Tidak ada data pada filter ini.");
                return;
            }
            simpanExcel(parent, print, "laporan_kas");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Gagal export Excel: " + e.getMessage());
        }
    }

    // =====================================================
    // LAPORAN TUNGGAKAN (akumulasi semua bulan, per mahasiswa)
    // =====================================================
    private static JasperPrint siapkanTunggakan(int bulan, int tahun, String namaBendahara) throws Exception {
        modelPembayaranKas kas = new modelPembayaranKas();
        List<modelPembayaranKas> data = kas.getDaftarTunggakanPeriode(bulan, tahun);
        if (data.isEmpty()) {
            return null;
        }

        Locale id = new Locale("id", "ID");
        String tgl = new SimpleDateFormat("dd MMMM yyyy", id).format(new java.util.Date());

        Map<String, Object> p = new HashMap<>();
        p.put("P_PERIODE", "Seluruh bulan yang tercatat, per " + tgl);
        p.put("P_TARIF", kas.getTarifKas());
        p.put("P_TGL_CETAK", tgl);
        p.put("P_BENDAHARA", namaBendahara);
        p.put(JRParameter.REPORT_LOCALE, id);

        return isiLaporan("/laporan/laporanTunggakan.jrxml", p, data);
    }

    public static void exportTunggakanPdf(Component parent, int bulan, int tahun, String bendahara) {
        try {
            JasperPrint print = siapkanTunggakan(bulan, tahun, bendahara);
            if (print == null) {
                JOptionPane.showMessageDialog(parent, "Tidak ada tunggakan pada periode ini.");
                return;
            }
            simpanPdf(parent, print, "tunggakan_kas");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Gagal export PDF: " + e.getMessage());
        }
    }

    public static void exportTunggakanExcel(Component parent, int bulan, int tahun, String bendahara) {
        try {
            JasperPrint print = siapkanTunggakan(bulan, tahun, bendahara);
            if (print == null) {
                JOptionPane.showMessageDialog(parent, "Tidak ada tunggakan.");
                return;
            }
            simpanExcel(parent, print, "tunggakan_kas");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Gagal export Excel: " + e.getMessage());
        }
    }

}

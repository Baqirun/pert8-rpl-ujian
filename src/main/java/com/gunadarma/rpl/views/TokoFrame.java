package com.gunadarma.rpl.views;

import com.gunadarma.rpl.models.ProdukModels;
import com.gunadarma.rpl.models.ProdukRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

@Component
public class TokoFrame extends JFrame {
    @Autowired
    private ProdukRepository repo;

    private JTextField txtId = new JTextField(5); // Hidden atau Read-only
    private JTextField txtNama = new JTextField(10);
    private JTextField txtHarga = new JTextField(10);
    private JTextField txtStok = new JTextField(5);
    private JTable table;
    private DefaultTableModel tableModel;

    public void init() {
        setTitle("Manajemen Toko Pro");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel Input
        JPanel panelInput = new JPanel(new GridLayout(5, 2));
        txtId.setEditable(false); // ID tidak boleh diubah manual

        panelInput.add(new JLabel(" ID:")); panelInput.add(txtId);
        panelInput.add(new JLabel(" Nama Barang:")); panelInput.add(txtNama);
        panelInput.add(new JLabel(" Harga:")); panelInput.add(txtHarga);
        panelInput.add(new JLabel(" Stok:")); panelInput.add(txtStok);

        // Panel Tombol
        JPanel panelTombol = new JPanel();
        JButton btnSimpan = new JButton("Tambah/Simpan");
        JButton btnUpdate = new JButton("Update");
        JButton btnHapus = new JButton("Hapus");
        JButton btnClear = new JButton("Clear");

        panelTombol.add(btnSimpan);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnHapus);
        panelTombol.add(btnClear);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelInput, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        // Tabel
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama", "Harga", "Stok"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- LOGIC EVENT ---

        // Klik Tabel (Pilih data untuk di-edit/hapus)
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtId.setText(table.getValueAt(row, 0).toString());
                txtNama.setText(table.getValueAt(row, 1).toString());
                txtHarga.setText(table.getValueAt(row, 2).toString());
                txtStok.setText(table.getValueAt(row, 3).toString());
            }
        });

        // --- LOGIC EVENT DENGAN VALIDASI & DIALOG ---

        // Tombol Simpan (Create)
        btnSimpan.addActionListener(e -> {
            try {
                // Validasi: Cek apakah ada field yang kosong
                if (txtNama.getText().isEmpty() || txtHarga.getText().isEmpty() || txtStok.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Semua kolom (Nama, Harga, Stok) harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                ProdukModels p = new ProdukModels();
                p.setNama(txtNama.getText());
                p.setHarga(Double.parseDouble(txtHarga.getText())); // Potensi error NumberFormatException
                p.setStok(Integer.parseInt(txtStok.getText()));     // Potensi error NumberFormatException

                repo.save(p);
                JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");
                resetAndRefresh();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Terjadi kesalahan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Tombol Update
        btnUpdate.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu yang ingin diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Long id = Long.parseLong(txtId.getText());
                ProdukModels p = repo.findById(id).orElseThrow();

                p.setNama(txtNama.getText());
                p.setHarga(Double.parseDouble(txtHarga.getText()));
                p.setStok(Integer.parseInt(txtStok.getText()));

                repo.save(p);
                JOptionPane.showMessageDialog(this, "Data berhasil diperbarui!");
                resetAndRefresh();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!", "Error Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Tombol Hapus (Delete)
        btnHapus.addActionListener(e -> {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Dialog Konfirmasi sebelum hapus
            int konfirmasi = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin menghapus produk ini?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION);

            if (konfirmasi == JOptionPane.YES_OPTION) {
                try {
                    repo.deleteById(Long.parseLong(txtId.getText()));
                    JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                    resetAndRefresh();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + ex.getMessage());
                }
            }
        });

        btnClear.addActionListener(e -> clearFields());

        loadData();
        setVisible(true);
    }

    private void resetAndRefresh() {
        clearFields();
        loadData();
    }

    private void clearFields() {
        txtId.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        table.clearSelection();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        repo.findAll().forEach(p -> {
            tableModel.addRow(new Object[]{p.getId(), p.getNama(), p.getHarga(), p.getStok()});
        });
    }
}
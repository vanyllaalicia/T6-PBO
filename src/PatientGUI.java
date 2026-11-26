
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.Callable;

public class PatientGUI extends JFrame {

    private PatientDAO dao = new PatientDAO();

    private JTextField inputNama = new JTextField();

    private JComboBox<String> pilihanPoli = new JComboBox<>(
        new String[]{
            "Poli Umum",
            "Poli Gigi",
            "Poli Anak",
            "Poli Mata"
        }
    );

    private DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nama Pasien", "Nama Poli"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private JTable tabel = new JTable(model);

    private JButton tombolTambah = new JButton("Tambah");
    private JButton tombolUpdate = new JButton("Update");
    private JButton tombolHapus = new JButton("Hapus");
    private JButton tombolReset = new JButton("Reset");

    private JLabel status = new JLabel("Status: Ready");

    public PatientGUI() {

        setTitle("Hospital Patient Management");
        setSize(650, 470);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // PANEL UTAMA
        JPanel utama = new JPanel(new BorderLayout(10, 15));
        utama.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));
        utama.setBackground(new Color(245, 248, 252));

        // JUDUL
        JLabel judul = new JLabel("HOSPITAL PATIENT MANAGEMENT");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(new Color(30, 75, 120));

        // FORM
        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Data Pasien"));
        form.setBackground(Color.WHITE);

        form.add(new JLabel("Nama Pasien"));
        form.add(inputNama);

        form.add(new JLabel("Nama Poli"));
        form.add(pilihanPoli);

        // TOMBOL
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.setBackground(Color.WHITE);

        panelTombol.add(tombolTambah);
        panelTombol.add(tombolUpdate);
        panelTombol.add(tombolHapus);
        panelTombol.add(tombolReset);

        // PANEL ATAS
        JPanel panelAtas = new JPanel(new BorderLayout(10, 12));
        panelAtas.setBackground(new Color(245, 248, 252));

        panelAtas.add(judul, BorderLayout.NORTH);
        panelAtas.add(form, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        utama.add(panelAtas, BorderLayout.NORTH);

        // TABEL
        tabel.setRowHeight(28);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tabel);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Daftar Pasien")
        );

        utama.add(scrollPane, BorderLayout.CENTER);

        // STATUS
        status.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        utama.add(status, BorderLayout.SOUTH);

        add(utama);

        // EVENT TOMBOL
        tombolTambah.addActionListener(e -> tambahPasien());
        tombolUpdate.addActionListener(e -> updatePasien());
        tombolHapus.addActionListener(e -> hapusPasien());
        tombolReset.addActionListener(e -> resetForm());

        // MEMILIH DATA DARI TABEL
        tabel.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = tabel.getSelectedRow();

                if (row != -1) {
                    inputNama.setText(
                        model.getValueAt(row, 1).toString()
                    );

                    pilihanPoli.setSelectedItem(
                        model.getValueAt(row, 2).toString()
                    );
                }
            }
        });

        // MEMUAT DATA SAAT APLIKASI DIBUKA
        tampilkanPasien();
    }

    // CREATE
    private void tambahPasien() {

        String nama = inputNama.getText().trim();
        String poli = pilihanPoli.getSelectedItem().toString();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pasien wajib diisi!");
            return;
        }

        Patient pasien = new Patient(nama, poli);

        jalankanThread(
            "Saving...",
            "Pasien berhasil ditambahkan!",
            () -> dao.addPatient(pasien)
        );
    }

    // UPDATE
    private void updatePasien() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pasien dari tabel!");
            return;
        }

        String nama = inputNama.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pasien wajib diisi!");
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String poli = pilihanPoli.getSelectedItem().toString();

        Patient pasien = new Patient(id, nama, poli);

        jalankanThread(
            "Updating...",
            "Data pasien berhasil diperbarui!",
            () -> dao.updatePatient(pasien)
        );
    }

    // DELETE
    private void hapusPasien() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pasien dari tabel!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus pasien ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        jalankanThread(
            "Deleting...",
            "Pasien berhasil dihapus!",
            () -> dao.deletePatient(id)
        );
    }

    // READ
    private void tampilkanPasien() {

        setBusy(true, "Loading data...");

        new Thread(() -> {

            List<Patient> data = dao.getAllPatients();

            SwingUtilities.invokeLater(() -> {

                model.setRowCount(0);

                for (Patient p : data) {
                    model.addRow(new Object[]{
                        p.getId(),
                        p.getNama(),
                        p.getNamaPoli()
                    });
                }

                setBusy(false, "Data pasien berhasil dimuat.");
            });

        }).start();
    }

    // MENJALANKAN PROSES DATABASE DI THREAD TERPISAH
    private void jalankanThread(
        String pesanLoading,
        String pesanBerhasil,
        Callable<Boolean> proses
    ) {

        setBusy(true, pesanLoading);

        new Thread(() -> {

            boolean berhasil = false;

            try {
                berhasil = proses.call();
            } catch (Exception e) {
                e.printStackTrace();
            }

            final boolean hasil = berhasil;

            SwingUtilities.invokeLater(() -> {

                if (hasil) {
                    resetForm();
                    status.setText("Status: " + pesanBerhasil);
                    tampilkanPasien();
                } else {
                    setBusy(false, "Operasi database gagal!");
                    JOptionPane.showMessageDialog(
                        this,
                        "Gagal memproses data pasien!"
                    );
                }
            });

        }).start();
    }

    // RESET FORM
    private void resetForm() {

        inputNama.setText("");
        pilihanPoli.setSelectedIndex(0);
        tabel.clearSelection();
    }

    // MENGATUR TOMBOL SELAMA PROSES
    private void setBusy(boolean busy, String pesan) {

        tombolTambah.setEnabled(!busy);
        tombolUpdate.setEnabled(!busy);
        tombolHapus.setEnabled(!busy);
        tombolReset.setEnabled(!busy);

        inputNama.setEnabled(!busy);
        pilihanPoli.setEnabled(!busy);

        status.setText("Status: " + pesan);
    }
}

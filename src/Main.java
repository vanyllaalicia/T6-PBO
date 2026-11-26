
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            PatientGUI aplikasi = new PatientGUI();
            aplikasi.setVisible(true);
        });
    }
}

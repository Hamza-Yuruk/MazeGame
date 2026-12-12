import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // Tüm Swing yazılarında sistem yazı yumuşatmasını aç
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            LabirentPenceresi pencere = new LabirentPenceresi();
            pencere.setVisible(true);
        });
    }
}
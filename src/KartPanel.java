import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Yuvarlatılmış köşeli, ince kenarlıklı ve isteğe bağlı yumuşak gölgeli kart. */
public class KartPanel extends JPanel {
    private static final int GOLGE_PAYI = 12;

    private final Color dolgu;
    private final boolean golgeli;
    private final int yaricap;

    public KartPanel(int icBosluk) {
        this(icBosluk, Tema.KART, true, 26);
    }

    public KartPanel(int icBosluk, Color dolgu, boolean golgeli, int yaricap) {
        this.dolgu = dolgu;
        this.golgeli = golgeli;
        this.yaricap = yaricap;
        setOpaque(false);
        int pay = golgeli ? GOLGE_PAYI : 0;
        setBorder(BorderFactory.createEmptyBorder(pay + icBosluk, pay + icBosluk,
                                                  pay + icBosluk, pay + icBosluk));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        int pay = golgeli ? GOLGE_PAYI : 0;
        int x = pay;
        int y = pay;
        int w = getWidth() - pay * 2;
        int h = getHeight() - pay * 2;

        if (golgeli) {
            for (int i = GOLGE_PAYI; i > 0; i -= 2) {
                g2.setColor(new Color(0, 0, 0, 10));
                g2.fillRoundRect(x - i, y - i + 6, w + i * 2, h + i * 2, yaricap + i * 2, yaricap + i * 2);
            }
        }

        g2.setColor(dolgu);
        g2.fillRoundRect(x, y, w - 1, h - 1, yaricap, yaricap);
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(Tema.alfa(Tema.KENAR_ACIK, 140));
        g2.drawRoundRect(x, y, w - 1, h - 1, yaricap, yaricap);
        g2.dispose();
    }
}

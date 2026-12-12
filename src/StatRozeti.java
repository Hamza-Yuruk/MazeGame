import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/** Yuvarlatılmış hap (pill) şeklinde küçük bilgi rozeti: ● BAŞLIK  değer */
public class StatRozeti extends JComponent {
    private static final int YUKSEKLIK = 30;
    private static final int NOKTA = 8;

    private final Font baslikFont = Tema.font(Font.BOLD, 11);
    private final Font degerFont = Tema.font(Font.BOLD, 13);
    private String baslik = "";
    private String deger = "";
    private Color renk;
    private boolean yildizIkonu;

    public StatRozeti(Color renk) {
        this.renk = renk;
        setOpaque(false);
        setAlignmentX(CENTER_ALIGNMENT);
    }

    public void setIcerik(String baslik, String deger) {
        this.baslik = baslik;
        this.deger = deger;
        revalidate();
        repaint();
    }

    public void setRenk(Color renk) {
        this.renk = renk;
        repaint();
    }

    /** true ise baştaki nokta yerine küçük altın yıldız çizilir. */
    public void setYildizIkonu(boolean yildizIkonu) {
        this.yildizIkonu = yildizIkonu;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fb = getFontMetrics(baslikFont);
        FontMetrics fd = getFontMetrics(degerFont);
        int genislik = 12 + NOKTA + 8 + fb.stringWidth(baslik) + 8 + fd.stringWidth(deger) + 14;
        return new Dimension(genislik, YUKSEKLIK);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(Tema.alfa(renk, 30));
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setColor(Tema.alfa(renk, 120));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);

        int x = 12;
        if (yildizIkonu) {
            Tema.yildizCiz(g2, x + NOKTA / 2.0, h / 2.0, NOKTA + 6, true);
        } else {
            g2.setColor(renk);
            g2.fillOval(x, (h - NOKTA) / 2, NOKTA, NOKTA);
        }
        x += NOKTA + 8;

        g2.setFont(baslikFont);
        FontMetrics fb = g2.getFontMetrics();
        g2.setColor(Tema.YAZI_IKINCIL);
        g2.drawString(baslik, x, (h - fb.getHeight()) / 2 + fb.getAscent());
        x += fb.stringWidth(baslik) + 8;

        g2.setFont(degerFont);
        FontMetrics fd = g2.getFontMetrics();
        g2.setColor(Tema.karistir(renk, Color.WHITE, 0.45));
        g2.drawString(deger, x, (h - fd.getHeight()) / 2 + fd.getAscent());
        g2.dispose();
    }
}

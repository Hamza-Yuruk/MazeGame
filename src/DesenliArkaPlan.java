import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import javax.swing.JPanel;

/** Çok düşük opaklıkta dekoratif labirent deseni ve yumuşak ışıltılı arka plan. */
public class DesenliArkaPlan extends JPanel {
    private static final int HUCRE = 38;

    public DesenliArkaPlan() {
        setOpaque(true);
        setBackground(Tema.ARKA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        int w = getWidth();
        int h = getHeight();

        // Labirent deseni: her hücrede deterministik olarak üst veya sol duvar
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(Tema.alfa(Tema.YAZI_IKINCIL, 16));
        for (int r = 0; r * HUCRE < h + HUCRE; r++) {
            for (int c = 0; c * HUCRE < w + HUCRE; c++) {
                int x = c * HUCRE;
                int y = r * HUCRE;
                if ((karma(r, c) & 1) == 0) {
                    g2.drawLine(x, y, x + HUCRE, y);
                } else {
                    g2.drawLine(x, y, x, y + HUCRE);
                }
            }
        }

        // Yumuşak renkli ışıltılar
        float yaricap = Math.max(w, h) * 0.55f;
        if (yaricap > 0) {
            g2.setPaint(new RadialGradientPaint(w * 0.5f, h * 0.30f, yaricap,
                    new float[] {0f, 1f},
                    new Color[] {Tema.alfa(Tema.MAVI, 40), Tema.alfa(Tema.MAVI, 0)}));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(w * 0.85f, h * 0.95f, yaricap * 0.7f,
                    new float[] {0f, 1f},
                    new Color[] {Tema.alfa(Tema.YESIL, 26), Tema.alfa(Tema.YESIL, 0)}));
            g2.fillRect(0, 0, w, h);
        }
        g2.dispose();
    }

    private static int karma(int r, int c) {
        int k = r * 73856093 ^ c * 19349663 ^ 0x5bd1e995;
        k ^= k >>> 13;
        k *= 0x5bd1e995;
        k ^= k >>> 15;
        return k;
    }
}

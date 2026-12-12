import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;
import javax.swing.JComponent;

/** Parlayan yeşil daire içinde onay işareti. */
public class BasariIkonu extends JComponent {
    private final int boyut;

    public BasariIkonu(int boyut) {
        this.boyut = boyut;
        Dimension d = new Dimension(boyut, boyut);
        setPreferredSize(d);
        setMaximumSize(d);
        setMinimumSize(d);
        setAlignmentX(CENTER_ALIGNMENT);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        float merkez = boyut / 2f;

        // Dış parlama
        g2.setPaint(new RadialGradientPaint(merkez, merkez, merkez,
                new float[] {0.45f, 1f},
                new Color[] {Tema.alfa(Tema.YESIL, 90), Tema.alfa(Tema.YESIL, 0)}));
        g2.fillOval(0, 0, boyut, boyut);

        // Ana daire
        int d = Math.round(boyut * 0.64f);
        int o = (boyut - d) / 2;
        g2.setPaint(new GradientPaint(0, o, Tema.karistir(Tema.YESIL, Color.WHITE, 0.18),
                                      0, o + d, Tema.karistir(Tema.YESIL, Color.BLACK, 0.18)));
        g2.fillOval(o, o, d, d);
        g2.setColor(Tema.alfa(Color.WHITE, 70));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(o + 1, o + 1, d - 2, d - 2);

        // Onay işareti
        Path2D onay = new Path2D.Float();
        onay.moveTo(o + d * 0.28, o + d * 0.53);
        onay.lineTo(o + d * 0.44, o + d * 0.68);
        onay.lineTo(o + d * 0.73, o + d * 0.36);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(d * 0.10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(onay);
        g2.dispose();
    }
}

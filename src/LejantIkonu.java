import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** Lejant ve logo için küçük çizim ikonları. */
public class LejantIkonu implements Icon {
    public enum Tur { BASLANGIC, CIKIS, KESIF, ROTA, LOGO }

    private final Tur tur;
    private final int boyut;

    public LejantIkonu(Tur tur, int boyut) {
        this.tur = tur;
        this.boyut = boyut;
    }

    @Override
    public int getIconWidth() {
        return boyut;
    }

    @Override
    public int getIconHeight() {
        return boyut;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        g2.translate(x, y);
        int s = boyut;

        switch (tur) {
            case BASLANGIC:
                g2.setColor(Tema.alfa(Tema.YESIL, 90));
                g2.fillRoundRect(1, 1, s - 2, s - 2, 6, 6);
                g2.setColor(Tema.YESIL);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, s - 3, s - 3, 6, 6);
                break;
            case CIKIS:
                g2.setPaint(new GradientPaint(0, 0, Tema.ALTIN, 0, s, Tema.AMBER));
                g2.fillRoundRect(1, 1, s - 2, s - 2, 6, 6);
                g2.setColor(java.awt.Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(s / 2 - s / 4, s / 2 - s / 4, s / 2, s / 2);
                break;
            case KESIF:
                g2.setColor(Tema.alfa(Tema.TURKUAZ, 90));
                g2.fillRoundRect(2, 2, s - 4, s - 4, 6, 6);
                g2.setColor(Tema.alfa(Tema.TURKUAZ, 180));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(2, 2, s - 5, s - 5, 6, 6);
                break;
            case ROTA: {
                Path2D yol = new Path2D.Float();
                yol.moveTo(2, s * 0.75);
                yol.lineTo(s * 0.42, s * 0.75);
                yol.lineTo(s * 0.42, s * 0.28);
                yol.lineTo(s - 2, s * 0.28);
                g2.setColor(Tema.ALTIN);
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(yol);
                break;
            }
            case LOGO:
            default: {
                g2.setPaint(new GradientPaint(0, 0, Tema.MAVI, s, s, Tema.YESIL));
                g2.fillRoundRect(0, 0, s, s, s / 3, s / 3);
                Path2D yol = new Path2D.Float();
                yol.moveTo(s * 0.28, s * 0.28);
                yol.lineTo(s * 0.72, s * 0.28);
                yol.lineTo(s * 0.72, s * 0.50);
                yol.lineTo(s * 0.28, s * 0.50);
                yol.lineTo(s * 0.28, s * 0.72);
                yol.lineTo(s * 0.72, s * 0.72);
                g2.setColor(java.awt.Color.WHITE);
                g2.setStroke(new BasicStroke(s * 0.09f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(yol);
                break;
            }
        }
        g2.dispose();
    }
}

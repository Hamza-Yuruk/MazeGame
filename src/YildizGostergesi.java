import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import javax.swing.JComponent;
import javax.swing.Timer;

/** 1-3 yıldızlı derecelendirme; animasyonla sırayla "patlayarak" belirir. */
public class YildizGostergesi extends JComponent {
    private static final int TOPLAM = 3;
    private static final int GECIKME_MS = 260;
    private static final int BUYUME_MS = 380;

    private final int boyut;
    private int yildiz;
    private long baslangicMs;
    private final Timer zamanlayici;

    public YildizGostergesi(int boyut) {
        this.boyut = boyut;
        Dimension d = new Dimension(boyut * TOPLAM + (boyut / 3) * (TOPLAM - 1) + 16, boyut + 16);
        setPreferredSize(d);
        setMaximumSize(d);
        setMinimumSize(d);
        setAlignmentX(CENTER_ALIGNMENT);
        setOpaque(false);
        zamanlayici = new Timer(16, e -> {
            if (System.currentTimeMillis() - baslangicMs > GECIKME_MS * TOPLAM + BUYUME_MS) {
                ((Timer) e.getSource()).stop();
            }
            repaint();
        });
    }

    public void setYildiz(int yildiz) {
        this.yildiz = Math.max(0, Math.min(TOPLAM, yildiz));
        repaint();
    }

    public void animasyonuBaslat() {
        baslangicMs = System.currentTimeMillis();
        zamanlayici.restart();
    }

    public void animasyonuDurdur() {
        zamanlayici.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        long gecen = System.currentTimeMillis() - baslangicMs;
        int aralik = boyut / 3;
        int toplamW = boyut * TOPLAM + aralik * (TOPLAM - 1);
        double x0 = (getWidth() - toplamW) / 2.0 + boyut / 2.0;
        double cy = getHeight() / 2.0;

        for (int i = 0; i < TOPLAM; i++) {
            double cx = x0 + i * (boyut + aralik);
            boolean dolu = i < yildiz;
            // Ortadaki yıldız hafifçe büyük ve yukarıda
            double temel = i == 1 ? boyut * 1.1 : boyut * 0.92;
            double y = i == 1 ? cy - boyut * 0.06 : cy + boyut * 0.04;
            double olcek = 1.0;
            if (dolu) {
                double t = (gecen - i * GECIKME_MS) / (double) BUYUME_MS;
                olcek = t <= 0 ? 0 : t >= 1 ? 1 : geriYaylanma(t);
            }
            // Önce boş yuva, sonra dolu yıldız üstüne büyüyerek gelir
            Tema.yildizCiz(g2, cx, y, temel, false);
            if (dolu && olcek > 0) {
                float parlama = (float) (temel * 0.95 * olcek);
                g2.setPaint(new RadialGradientPaint((float) cx, (float) y, parlama, new float[] {0f, 1f},
                        new Color[] {Tema.alfa(Tema.ALTIN, 110), Tema.alfa(Tema.ALTIN, 0)}));
                g2.fillOval((int) (cx - parlama), (int) (y - parlama), (int) (parlama * 2), (int) (parlama * 2));
                Tema.yildizCiz(g2, cx, y, temel * olcek, true);
            }
        }
        g2.dispose();
    }

    /** 0→1 arası, sonda hafif taşma yapan yumuşak eğri. */
    private static double geriYaylanma(double t) {
        double s = 1.70158;
        double u = t - 1;
        return 1 + u * u * ((s + 1) * u + s);
    }
}

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.Random;
import javax.swing.Timer;

/**
 * Başarı ekranının arka planı: desenli zemin üzerinde yavaşça süzülen hafif
 * konfeti parçaları ve küçük yıldızlar (Graphics2D). Yalnızca ekran görünürken
 * çalışır (baslat / durdur).
 */
public class KutlamaPaneli extends DesenliArkaPlan {
    private static final int PARCA_SAYISI = 70;
    private static final Color[] RENKLER = {
        Tema.ALTIN, Tema.YESIL, Tema.MAVI, Tema.TURKUAZ, Tema.AMBER, Tema.MOR, Tema.KIRMIZI
    };

    private final Random random = new Random();
    private final double[] x = new double[PARCA_SAYISI];
    private final double[] y = new double[PARCA_SAYISI];
    private final double[] hiz = new double[PARCA_SAYISI];
    private final double[] salinim = new double[PARCA_SAYISI];
    private final double[] aci = new double[PARCA_SAYISI];
    private final double[] donus = new double[PARCA_SAYISI];
    private final int[] renk = new int[PARCA_SAYISI];
    private final boolean[] yildizMi = new boolean[PARCA_SAYISI];
    private final Timer zamanlayici;
    private long tik;

    public KutlamaPaneli() {
        for (int i = 0; i < PARCA_SAYISI; i++) {
            parcaUret(i, true);
        }
        zamanlayici = new Timer(33, e -> {
            tik++;
            for (int i = 0; i < PARCA_SAYISI; i++) {
                y[i] += hiz[i];
                aci[i] += donus[i];
                if (y[i] > 1.05) {
                    parcaUret(i, false);
                }
            }
            repaint();
        });
    }

    private void parcaUret(int i, boolean ilk) {
        x[i] = random.nextDouble();
        y[i] = ilk ? random.nextDouble() * 1.1 - 0.1 : -0.05 - random.nextDouble() * 0.1;
        hiz[i] = 0.0015 + random.nextDouble() * 0.0030;
        salinim[i] = random.nextDouble() * Math.PI * 2;
        aci[i] = random.nextDouble() * Math.PI * 2;
        donus[i] = (random.nextDouble() - 0.5) * 0.12;
        renk[i] = random.nextInt(RENKLER.length);
        yildizMi[i] = random.nextDouble() < 0.22;
    }

    public void baslat() {
        zamanlayici.start();
    }

    public void durdur() {
        zamanlayici.stop();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        int w = getWidth();
        int h = getHeight();
        AffineTransform temel = g2.getTransform();
        for (int i = 0; i < PARCA_SAYISI; i++) {
            double px = x[i] * w + Math.sin(tik * 0.05 + salinim[i]) * 14;
            double py = y[i] * h;
            Color c = RENKLER[renk[i]];
            g2.translate(px, py);
            g2.rotate(aci[i]);
            if (yildizMi[i]) {
                g2.setColor(Tema.alfa(c, 120));
                g2.fill(Tema.yildizSekli(0, 0, 6, 2.6));
            } else {
                // Dönerken genişliği değişen ince kâğıt şerit
                double gen = 4 + Math.abs(Math.cos(aci[i] * 2)) * 5;
                g2.setColor(Tema.alfa(c, 95));
                g2.fillRoundRect((int) (-gen / 2), -2, (int) gen, 5, 2, 2);
            }
            g2.setTransform(temel);
        }
        g2.dispose();
    }
}

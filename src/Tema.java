import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/** Uygulamanın ortak renk paleti, yazı tipleri ve çizim yardımcıları. */
public final class Tema {
    private Tema() {
    }

    // Yüzeyler
    public static final Color ARKA = new Color(0x0F172A);
    public static final Color KART = new Color(0x1E293B);
    public static final Color KART_KOYU = new Color(0x172033);
    public static final Color KENAR = new Color(0x334155);
    public static final Color KENAR_ACIK = new Color(0x475569);

    // Yazılar
    public static final Color YAZI = new Color(0xF1F5F9);
    public static final Color YAZI_IKINCIL = new Color(0x94A3B8);
    public static final Color YAZI_SONUK = new Color(0x64748B);

    // Vurgular
    public static final Color YESIL = new Color(0x10B981);
    public static final Color MAVI = new Color(0x3B82F6);
    public static final Color AMBER = new Color(0xF59E0B);
    public static final Color KIRMIZI = new Color(0xEF4444);
    public static final Color TURKUAZ = new Color(0x22D3EE);
    public static final Color ALTIN = new Color(0xFACC15);

    private static final String AILE = fontAilesiSec();

    private static String fontAilesiSec() {
        try {
            for (String aile : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
                if ("Segoe UI".equals(aile)) {
                    return aile;
                }
            }
        } catch (RuntimeException e) {
            // Font listesi alınamazsa sistem sans-serif kullanılır.
        }
        return Font.SANS_SERIF;
    }

    public static Font font(int stil, float boyut) {
        return new Font(AILE, stil, Math.round(boyut));
    }

    /** Kenar ve yazı yumuşatmayı açar. */
    public static void kaliteliCizim(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color alfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alfa)));
    }

    public static Color karistir(Color a, Color b, double oran) {
        double t = Math.max(0, Math.min(1, oran));
        return new Color(
            (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
            (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Açık renkli zeminlerde koyu yazı kullanmak için. */
    public static boolean acikMi(Color c) {
        double parlaklik = (0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue()) / 255.0;
        return parlaklik > 0.6;
    }

    public static final Color MOR = new Color(0xA855F7);

    private static final Color[] ZORLUK_RENKLERI = {
        new Color(0x10B981), new Color(0x22C55E), new Color(0x84CC16), new Color(0xEAB308),
        new Color(0xF59E0B), new Color(0xF97316), new Color(0xEF4444), new Color(0xE11D48),
        new Color(0xD946EF), new Color(0x8B5CF6)
    };

    /** Seviye 1 (yeşil) → Seviye 10 (mor). */
    public static Color zorlukRengi(int seviye) {
        int i = Math.max(1, Math.min(ZORLUK_RENKLERI.length, seviye)) - 1;
        return ZORLUK_RENKLERI[i];
    }

    /** Merkezi (cx, cy) olan beş köşeli yıldız şekli. */
    public static Path2D yildizSekli(double cx, double cy, double disYaricap, double icYaricap) {
        Path2D yildiz = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double aci = -Math.PI / 2 + i * Math.PI / 5;
            double r = i % 2 == 0 ? disYaricap : icYaricap;
            double x = cx + Math.cos(aci) * r;
            double y = cy + Math.sin(aci) * r;
            if (i == 0) {
                yildiz.moveTo(x, y);
            } else {
                yildiz.lineTo(x, y);
            }
        }
        yildiz.closePath();
        return yildiz;
    }

    /** dolu yıldız: altın; boş yıldız: sönük kenar. */
    public static void yildizCiz(Graphics2D g2, double cx, double cy, double boyut, boolean dolu) {
        Path2D yildiz = yildizSekli(cx, cy, boyut / 2, boyut / 4.6);
        if (dolu) {
            g2.setPaint(new java.awt.GradientPaint((float) cx, (float) (cy - boyut / 2), ALTIN,
                                                  (float) cx, (float) (cy + boyut / 2), AMBER));
            g2.fill(yildiz);
            g2.setColor(alfa(Color.WHITE, 90));
            g2.setStroke(new java.awt.BasicStroke(Math.max(1f, (float) boyut / 22f)));
            g2.draw(yildiz);
        } else {
            g2.setColor(alfa(KENAR, 200));
            g2.fill(yildiz);
            g2.setColor(KENAR_ACIK);
            g2.setStroke(new java.awt.BasicStroke(1f));
            g2.draw(yildiz);
        }
    }

    /** 00:00 biçiminde süre. */
    public static String sureBicimle(long ms) {
        long sn = Math.max(0, ms) / 1000;
        return String.format("%02d:%02d", sn / 60, sn % 60);
    }

    /** Yazı yumuşatması açık, ortalanmış bir etiket. */
    public static JLabel etiket(String metin, int stil, float boyut, Color renk) {
        JLabel etiket = new JLabel(metin, SwingConstants.CENTER) {
            /** Yumuşatılmış (AA) kalın yazı ölçülenden biraz geniş çizilir; kırpılmasın diye pay bırak. */
            @Override
            public java.awt.Dimension getPreferredSize() {
                java.awt.Dimension d = super.getPreferredSize();
                if (getText() != null && !getText().isEmpty()) {
                    d.width += 4 + d.width / 10;
                }
                return d;
            }

            /** BoxLayout genişliği maksimuma göre sınırlar; UI'nin payasız ölçüsü yerine payı kullan. */
            @Override
            public java.awt.Dimension getMaximumSize() {
                return isMaximumSizeSet() ? super.getMaximumSize() : getPreferredSize();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                kaliteliCizim(g2);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        etiket.setFont(font(stil, boyut));
        etiket.setForeground(renk);
        etiket.setAlignmentX(JLabel.CENTER_ALIGNMENT);
        return etiket;
    }
}

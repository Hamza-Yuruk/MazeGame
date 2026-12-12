import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * Level seçme ekranındaki tıklanabilir kompakt kart:
 * numara dairesi, başlık, alt başlık (boyut / en iyi adım), zorluk rozeti ve
 * o seviyede kazanılmış en yüksek yıldız sayısı.
 */
public class SeviyeKarti extends JButton {
    public static final int VARSAYILAN_GENISLIK = 340;
    public static final int YUKSEKLIK = 72;

    private final Color vurgu;
    private String ikonMetni;
    private String baslik = "";
    private String altBaslik = "";
    private String rozet = "";
    private int yildiz;
    private boolean tamamlandi;
    private boolean vurgulu;

    public SeviyeKarti(String ikonMetni, Color vurgu) {
        this(ikonMetni, vurgu, VARSAYILAN_GENISLIK);
    }

    public SeviyeKarti(String ikonMetni, Color vurgu, int genislik) {
        this.ikonMetni = ikonMetni;
        this.vurgu = vurgu;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setFocusable(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(CENTER_ALIGNMENT);
        Dimension boyut = new Dimension(genislik, YUKSEKLIK);
        setPreferredSize(boyut);
        setMaximumSize(boyut);
        setMinimumSize(new Dimension(220, YUKSEKLIK));
    }

    public void setMetinler(String ikonMetni, String baslik, String altBaslik, String rozet) {
        this.ikonMetni = ikonMetni;
        this.baslik = baslik;
        this.altBaslik = altBaslik;
        this.rozet = rozet;
        setToolTipText(baslik + "  ·  " + altBaslik);
        repaint();
    }

    public void setIlerleme(int yildiz, boolean tamamlandi) {
        this.yildiz = Math.max(0, Math.min(3, yildiz));
        this.tamamlandi = tamamlandi;
        repaint();
    }

    public void setVurgulu(boolean vurgulu) {
        this.vurgulu = vurgulu;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);

        ButtonModel model = getModel();
        boolean hover = model.isRollover();
        boolean basili = model.isArmed() && model.isPressed();
        int w = getWidth();
        int h = getHeight() - 2;
        int r = 18;

        Color dolgu = basili ? Tema.KART_KOYU
                    : hover ? Tema.karistir(Tema.KART, vurgu, 0.10) : Tema.KART;
        g2.setColor(dolgu);
        g2.fillRoundRect(0, 0, w - 1, h, r, r);
        g2.setStroke(new BasicStroke(vurgulu || hover ? 1.6f : 1f));
        g2.setColor(vurgulu || hover ? Tema.alfa(vurgu, hover ? 220 : 160) : Tema.KENAR);
        g2.drawRoundRect(0, 0, w - 2, h - 1, r, r);

        // Sol kenardaki renkli şerit
        g2.setColor(vurgu);
        g2.fillRoundRect(0, 14, 4, h - 28, 4, 4);

        // Numara dairesi (tamamlandıysa dolu)
        int d = 40;
        int dx = 18;
        int dy = (h - d) / 2;
        g2.setColor(Tema.alfa(vurgu, tamamlandi ? 90 : 38));
        g2.fillOval(dx, dy, d, d);
        g2.setColor(Tema.alfa(vurgu, 210));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(dx, dy, d, d);
        g2.setFont(Tema.font(Font.BOLD, ikonMetni.length() > 1 ? 15 : 16));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Tema.karistir(vurgu, Color.WHITE, tamamlandi ? 0.75 : 0.25));
        g2.drawString(ikonMetni, dx + (d - fm.stringWidth(ikonMetni)) / 2,
                dy + (d - fm.getHeight()) / 2 + fm.getAscent());

        // Sağ üst: zorluk rozeti
        g2.setFont(Tema.font(Font.BOLD, 11));
        fm = g2.getFontMetrics();
        int rozetW = fm.stringWidth(rozet) + 18;
        int rozetH = 22;
        int rozetX = w - rozetW - 14;
        int rozetY = 11;
        g2.setColor(Tema.alfa(vurgu, 38));
        g2.fillRoundRect(rozetX, rozetY, rozetW, rozetH, rozetH, rozetH);
        g2.setColor(Tema.alfa(vurgu, 140));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(rozetX, rozetY, rozetW, rozetH, rozetH, rozetH);
        g2.setColor(Tema.karistir(vurgu, Color.WHITE, 0.25));
        g2.drawString(rozet, rozetX + 9, rozetY + (rozetH - fm.getHeight()) / 2 + fm.getAscent());

        // Sağ alt: en iyi yıldızlar
        int yildizBoyut = 15;
        int yildizAralik = 18;
        double ilkX = w - 14 - yildizBoyut / 2.0 - yildizAralik * 2;
        double yildizY = h - 19;
        for (int i = 0; i < 3; i++) {
            Tema.yildizCiz(g2, ilkX + i * yildizAralik, yildizY, yildizBoyut, i < yildiz);
        }

        // Başlık ve alt başlık
        int metinX = dx + d + 14;
        g2.setFont(Tema.font(Font.BOLD, 15));
        g2.setColor(Tema.YAZI);
        g2.drawString(kirp(g2, baslik, rozetX - metinX - 8), metinX, h / 2 - 3);
        g2.setFont(Tema.font(Font.PLAIN, 12));
        g2.setColor(Tema.YAZI_IKINCIL);
        g2.drawString(kirp(g2, altBaslik, (int) ilkX - yildizBoyut - metinX - 4), metinX, h / 2 + 15);
        g2.dispose();
    }

    private static String kirp(Graphics2D g2, String metin, int maks) {
        FontMetrics fm = g2.getFontMetrics();
        if (maks <= 0 || fm.stringWidth(metin) <= maks) {
            return metin;
        }
        String s = metin;
        while (s.length() > 1 && fm.stringWidth(s + "…") > maks) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "…";
    }
}

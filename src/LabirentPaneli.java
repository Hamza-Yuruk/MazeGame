import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public class LabirentPaneli extends JPanel {
    private static final Color ZEMIN_A = new Color(0x111A2C);
    private static final Color ZEMIN_B = new Color(0x131D30);
    private static final Color DUVAR = new Color(0x334155);
    private static final Color DUVAR_UST = new Color(0x4A5B74);
    private static final Color DUVAR_ALT = new Color(0x263247);

    private static final int DIS_BOSLUK = 22;
    private static final int TAHTA_BOSLUK = 10;
    private static final int KESIF_IZ_UZUNLUGU = 5;

    private static final Color SIS = new Color(0x070B14);
    private static final double SIS_YARICAP = 3.0;
    private static final int IPUCU_SURESI_MS = 2000;
    private static final int IPUCU_GIRIS_MS = 250;
    private static final int IPUCU_CIKIS_MS = 700;

    private final OyunMotoru motor;
    private int ziyaretAdim;
    private int yolAdim;

    private boolean sisModu;
    private List<Cell> ipucuHucreleri = new ArrayList<>();
    private long ipucuBaslangicMs;
    private final Timer ipucuZamanlayici;

    public LabirentPaneli(OyunMotoru motor) {
        this.motor = motor;
        setPreferredSize(new Dimension(640, 600));
        setBackground(Tema.ARKA);
        ipucuZamanlayici = new Timer(30, e -> {
            if (System.currentTimeMillis() - ipucuBaslangicMs >= IPUCU_SURESI_MS) {
                ipucuTemizle();
            } else {
                repaint();
            }
        });
    }

    // ------------------------------------------------------------ Sis / ipucu kontrolü

    public void setSisModu(boolean sisModu) {
        this.sisModu = sisModu;
        repaint();
    }

    public boolean isSisModu() {
        return sisModu;
    }

    /** Verilen hücreleri 2 saniye boyunca yumuşakça parlatıp söndürür. */
    public void ipucuGoster(List<Cell> hucreler) {
        ipucuHucreleri = new ArrayList<>(hucreler);
        ipucuBaslangicMs = System.currentTimeMillis();
        ipucuZamanlayici.restart();
        repaint();
    }

    public void ipucuTemizle() {
        ipucuZamanlayici.stop();
        ipucuHucreleri = new ArrayList<>();
        repaint();
    }

    public boolean ipucuAktifMi() {
        return !ipucuHucreleri.isEmpty();
    }

    /** AI görselleştirmesinde kaç ziyaret / yol hücresinin çizileceğini belirler. */
    public void setAnimasyonIlerlemesi(int ziyaretAdim, int yolAdim) {
        this.ziyaretAdim = Math.max(0, ziyaretAdim);
        this.yolAdim = Math.max(0, yolAdim);
        repaint();
    }

    public void animasyonuTemizle() {
        setAnimasyonIlerlemesi(0, 0);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);

        Labirent labirent = motor.getLabirent();
        int satirlar = labirent.getSatirSayisi();
        int sutunlar = labirent.getSutunSayisi();

        int pay = DIS_BOSLUK + TAHTA_BOSLUK;
        int hucre = Math.min((getWidth() - pay * 2) / sutunlar, (getHeight() - pay * 2) / satirlar);
        hucre = Math.max(hucre, 8);

        int genislik = hucre * sutunlar;
        int yukseklik = hucre * satirlar;
        int bx = (getWidth() - genislik) / 2;
        int by = (getHeight() - yukseklik) / 2;

        tahtaCiz(g2, bx, by, genislik, yukseklik);

        Graphics2D gt = (Graphics2D) g2.create();
        gt.clip(new RoundRectangle2D.Float(bx, by, genislik, yukseklik, 14, 14));

        zeminCiz(gt, labirent, bx, by, hucre);
        kesifCiz(gt, bx, by, hucre);
        izCiz(gt, bx, by, hucre);
        duvarlariCiz(gt, labirent, bx, by, hucre);
        baslangicCiz(gt, labirent.getBaslangic(), bx, by, hucre);
        cikisCiz(gt, labirent.getCikis(), bx, by, hucre);
        rotaCiz(gt, bx, by, hucre);
        sisCiz(gt, labirent, bx, by, hucre);
        ipucuCiz(gt, bx, by, hucre);
        oyuncuCiz(gt, bx, by, hucre);

        gt.dispose();
        g2.dispose();
    }

    // ------------------------------------------------------------ Tahta

    private void tahtaCiz(Graphics2D g2, int bx, int by, int genislik, int yukseklik) {
        int x = bx - TAHTA_BOSLUK;
        int y = by - TAHTA_BOSLUK;
        int w = genislik + TAHTA_BOSLUK * 2;
        int h = yukseklik + TAHTA_BOSLUK * 2;
        int r = 22;

        for (int i = 14; i > 0; i -= 2) {
            g2.setColor(new Color(0, 0, 0, 12));
            g2.fillRoundRect(x - i, y - i + 8, w + i * 2, h + i * 2, r + i * 2, r + i * 2);
        }
        g2.setColor(Tema.KART);
        g2.fillRoundRect(x, y, w, h, r, r);
        g2.setColor(Tema.alfa(Tema.KENAR_ACIK, 150));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(x, y, w - 1, h - 1, r, r);
    }

    private void zeminCiz(Graphics2D g2, Labirent labirent, int bx, int by, int hucre) {
        boolean doku = hucre >= 14;
        for (int r = 0; r < labirent.getSatirSayisi(); r++) {
            for (int c = 0; c < labirent.getSutunSayisi(); c++) {
                if (labirent.getHucre(r, c).isWall()) {
                    continue;
                }
                int x = bx + c * hucre;
                int y = by + r * hucre;
                g2.setColor((r + c) % 2 == 0 ? ZEMIN_A : ZEMIN_B);
                g2.fillRect(x, y, hucre, hucre);
                if (doku) {
                    g2.setColor(Tema.alfa(Color.WHITE, 10));
                    g2.fillOval(x + hucre / 2 - 1, y + hucre / 2 - 1, 2, 2);
                }
            }
        }
    }

    private void duvarlariCiz(Graphics2D g2, Labirent labirent, int bx, int by, int hucre) {
        int satirlar = labirent.getSatirSayisi();
        int sutunlar = labirent.getSutunSayisi();
        int serit = Math.max(2, hucre / 7);

        for (int r = 0; r < satirlar; r++) {
            for (int c = 0; c < sutunlar; c++) {
                if (!labirent.getHucre(r, c).isWall()) {
                    continue;
                }
                int x = bx + c * hucre;
                int y = by + r * hucre;
                g2.setColor(DUVAR);
                g2.fillRect(x, y, hucre, hucre);

                boolean ustAcik = r == 0 || !labirent.getHucre(r - 1, c).isWall();
                boolean altAcik = r + 1 < satirlar && !labirent.getHucre(r + 1, c).isWall();

                if (ustAcik) {
                    g2.setColor(DUVAR_UST);
                    g2.fillRect(x, y, hucre, serit);
                }
                if (altAcik) {
                    g2.setColor(DUVAR_ALT);
                    g2.fillRect(x, y + hucre - serit, hucre, serit);
                    // Alt zemine düşen yumuşak gölge
                    int golge = Math.max(3, hucre / 3);
                    g2.setPaint(new GradientPaint(0, y + hucre, new Color(0, 0, 0, 95),
                                                  0, y + hucre + golge, new Color(0, 0, 0, 0)));
                    g2.fillRect(x, y + hucre, hucre, golge);
                }
            }
        }
    }

    // ------------------------------------------------------------ S / E

    private void baslangicCiz(Graphics2D g2, Cell hucreS, int bx, int by, int hucre) {
        int x = bx + hucreS.getCol() * hucre;
        int y = by + hucreS.getRow() * hucre;
        int ic = Math.max(1, Math.round(hucre * 0.1f));
        int r = Math.max(4, hucre / 3);

        g2.setColor(Tema.alfa(Tema.YESIL, 70));
        g2.fillRoundRect(x + ic, y + ic, hucre - ic * 2, hucre - ic * 2, r, r);
        g2.setColor(Tema.alfa(Tema.YESIL, 210));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x + ic, y + ic, hucre - ic * 2 - 1, hucre - ic * 2 - 1, r, r);
        harfCiz(g2, "S", x, y, hucre, Tema.karistir(Tema.YESIL, Color.WHITE, 0.4));
    }

    private void cikisCiz(Graphics2D g2, Cell hucreE, int bx, int by, int hucre) {
        int x = bx + hucreE.getCol() * hucre;
        int y = by + hucreE.getRow() * hucre;
        float cx = x + hucre / 2f;
        float cy = y + hucre / 2f;

        float parlama = hucre * 1.4f;
        g2.setPaint(new RadialGradientPaint(cx, cy, parlama, new float[] {0f, 1f},
                new Color[] {Tema.alfa(Tema.AMBER, 140), Tema.alfa(Tema.AMBER, 0)}));
        g2.fill(new Ellipse2D.Float(cx - parlama, cy - parlama, parlama * 2, parlama * 2));

        int ic = Math.max(1, Math.round(hucre * 0.08f));
        int r = Math.max(4, hucre / 3);
        g2.setPaint(new GradientPaint(0, y, Tema.ALTIN, 0, y + hucre, Tema.AMBER));
        g2.fillRoundRect(x + ic, y + ic, hucre - ic * 2, hucre - ic * 2, r, r);

        // Hedef simgesi: halka + merkez nokta
        float halka = hucre * 0.26f;
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1.4f, hucre * 0.07f)));
        g2.draw(new Ellipse2D.Float(cx - halka, cy - halka, halka * 2, halka * 2));
        float nokta = Math.max(1.5f, hucre * 0.09f);
        g2.fill(new Ellipse2D.Float(cx - nokta, cy - nokta, nokta * 2, nokta * 2));
    }

    // ------------------------------------------------------------ AI

    private YapayZekaOyuncu cozulmusYapayZeka() {
        Oyuncu oyuncu = motor.getOyuncu();
        if (oyuncu instanceof YapayZekaOyuncu && ((YapayZekaOyuncu) oyuncu).cozulduMu()) {
            return (YapayZekaOyuncu) oyuncu;
        }
        return null;
    }

    private void kesifCiz(Graphics2D g2, int bx, int by, int hucre) {
        YapayZekaOyuncu yz = cozulmusYapayZeka();
        if (yz == null) {
            return;
        }
        List<Cell> ziyaretler = yz.getZiyaretEdilenler();
        int adet = Math.min(ziyaretAdim, ziyaretler.size());
        boolean animasyonSuruyor = adet < ziyaretler.size();
        int ic = Math.max(1, Math.round(hucre * 0.12f));
        int r = Math.max(4, Math.round(hucre * 0.35f));
        g2.setStroke(new BasicStroke(1f));

        for (int i = 0; i < adet; i++) {
            Cell z = ziyaretler.get(i);
            int x = bx + z.getCol() * hucre + ic;
            int y = by + z.getRow() * hucre + ic;
            int boyut = hucre - ic * 2;
            // Animasyon sürerken son keşfedilen birkaç hücre sönümlenen bir iz olarak parlar.
            int izSirasi = adet - 1 - i;
            int dolguAlfa = 55;
            int kenarAlfa = 105;
            if (animasyonSuruyor && izSirasi < KESIF_IZ_UZUNLUGU) {
                double guc = 1.0 - (double) izSirasi / KESIF_IZ_UZUNLUGU;
                dolguAlfa += (int) Math.round(130 * guc);
                kenarAlfa += (int) Math.round(130 * guc);
            }
            g2.setColor(Tema.alfa(Tema.TURKUAZ, dolguAlfa));
            g2.fillRoundRect(x, y, boyut, boyut, r, r);
            g2.setColor(Tema.alfa(Tema.TURKUAZ, kenarAlfa));
            g2.drawRoundRect(x, y, boyut - 1, boyut - 1, r, r);
        }
    }

    private void rotaCiz(Graphics2D g2, int bx, int by, int hucre) {
        YapayZekaOyuncu yz = cozulmusYapayZeka();
        if (yz == null) {
            return;
        }
        List<Cell> yol = yz.getYol();
        int adet = Math.min(yolAdim, yol.size());
        if (adet < 2) {
            return;
        }
        Path2D rota = new Path2D.Float();
        for (int i = 0; i < adet; i++) {
            Cell c = yol.get(i);
            float x = bx + c.getCol() * hucre + hucre / 2f;
            float y = by + c.getRow() * hucre + hucre / 2f;
            if (i == 0) {
                rota.moveTo(x, y);
            } else {
                rota.lineTo(x, y);
            }
        }
        g2.setColor(Tema.alfa(Tema.ALTIN, 60));
        g2.setStroke(new BasicStroke(hucre * 0.62f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(rota);
        g2.setColor(Tema.ALTIN);
        g2.setStroke(new BasicStroke(Math.max(3f, hucre * 0.30f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(rota);
        g2.setColor(Tema.alfa(Color.WHITE, 110));
        g2.setStroke(new BasicStroke(Math.max(1f, hucre * 0.08f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(rota);
    }

    // ------------------------------------------------------------ İnsan: iz, sis, ipucu

    private InsanOyuncu insanOyuncu() {
        Oyuncu oyuncu = motor.getOyuncu();
        return oyuncu instanceof InsanOyuncu ? (InsanOyuncu) oyuncu : null;
    }

    /** Oyuncunun geçtiği karelerde çok hafif iz (breadcrumb) noktaları. */
    private void izCiz(Graphics2D g2, int bx, int by, int hucre) {
        InsanOyuncu insan = insanOyuncu();
        if (insan == null) {
            return;
        }
        Cell konum = insan.getMevcutHucre();
        float nokta = Math.max(2f, hucre * 0.13f);
        int ic = Math.max(1, Math.round(hucre * 0.18f));
        for (Cell iz : insan.getIzler()) {
            if (iz.equals(konum)) {
                continue;
            }
            int x = bx + iz.getCol() * hucre;
            int y = by + iz.getRow() * hucre;
            g2.setColor(Tema.alfa(Tema.MAVI, 16));
            g2.fillRoundRect(x + ic, y + ic, hucre - ic * 2, hucre - ic * 2, hucre / 3, hucre / 3);
            g2.setColor(Tema.alfa(Tema.MAVI, 70));
            g2.fill(new Ellipse2D.Float(x + hucre / 2f - nokta / 2, y + hucre / 2f - nokta / 2, nokta, nokta));
        }
    }

    /**
     * Sis modu: oyuncunun 3 karelik yarıçapı tamamen görünür (kenarı yumuşak),
     * daha önce yürünen kareler ve hemen çevresi loş biçimde hatırlanır,
     * geri kalan harita koyu sis altında kalır.
     */
    private void sisCiz(Graphics2D g2, Labirent labirent, int bx, int by, int hucre) {
        InsanOyuncu insan = insanOyuncu();
        if (!sisModu || insan == null) {
            return;
        }
        int satirlar = labirent.getSatirSayisi();
        int sutunlar = labirent.getSutunSayisi();
        boolean[][] hatirlanan = new boolean[satirlar][sutunlar];
        boolean[][] yurunen = new boolean[satirlar][sutunlar];
        for (Cell iz : insan.getIzler()) {
            yurunen[iz.getRow()][iz.getCol()] = true;
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int r = iz.getRow() + dr;
                    int c = iz.getCol() + dc;
                    if (r >= 0 && r < satirlar && c >= 0 && c < sutunlar) {
                        hatirlanan[r][c] = true;
                    }
                }
            }
        }

        Cell konum = insan.getMevcutHucre();
        for (int r = 0; r < satirlar; r++) {
            for (int c = 0; c < sutunlar; c++) {
                double d = Math.hypot(r - konum.getRow(), c - konum.getCol());
                int alfa;
                if (d <= SIS_YARICAP - 0.5) {
                    alfa = 0;
                } else if (d < SIS_YARICAP + 0.5) {
                    alfa = (int) Math.round(255 * (d - (SIS_YARICAP - 0.5)));
                } else {
                    alfa = 255; // Keşfedilmemiş alan tamamen karanlık (çıkış parıltısı sızmasın)
                }
                if (yurunen[r][c]) {
                    alfa = Math.min(alfa, 120);
                } else if (hatirlanan[r][c]) {
                    alfa = Math.min(alfa, 165);
                }
                if (alfa > 0) {
                    g2.setColor(Tema.alfa(SIS, alfa));
                    g2.fillRect(bx + c * hucre, by + r * hucre, hucre, hucre);
                }
            }
        }
    }

    /** İpucu: oyuncudan çıkışa doğru en kısa yolun ilk adımları, yeşil→altın parıltı. */
    private void ipucuCiz(Graphics2D g2, int bx, int by, int hucre) {
        if (ipucuHucreleri.isEmpty()) {
            return;
        }
        long t = System.currentTimeMillis() - ipucuBaslangicMs;
        double giris = Math.min(1.0, t / (double) IPUCU_GIRIS_MS);
        double cikis = t > IPUCU_SURESI_MS - IPUCU_CIKIS_MS
                ? Math.max(0.0, (IPUCU_SURESI_MS - t) / (double) IPUCU_CIKIS_MS) : 1.0;
        double nabiz = 0.85 + 0.15 * Math.sin(t / 120.0);
        double guc = giris * cikis * nabiz;
        if (guc <= 0) {
            return;
        }

        // Oyuncudan başlayan yumuşak çizgi
        Path2D cizgi = new Path2D.Float();
        Cell konum = motor.getOyuncu().getMevcutHucre();
        cizgi.moveTo(bx + konum.getCol() * hucre + hucre / 2f, by + konum.getRow() * hucre + hucre / 2f);
        for (Cell c : ipucuHucreleri) {
            cizgi.lineTo(bx + c.getCol() * hucre + hucre / 2f, by + c.getRow() * hucre + hucre / 2f);
        }
        g2.setColor(Tema.alfa(Tema.YESIL, (int) (70 * guc)));
        g2.setStroke(new BasicStroke(hucre * 0.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cizgi);

        int n = ipucuHucreleri.size();
        for (int i = 0; i < n; i++) {
            Cell c = ipucuHucreleri.get(i);
            double oran = n <= 1 ? 1.0 : i / (double) (n - 1);
            Color renk = Tema.karistir(Tema.YESIL, Tema.ALTIN, oran);
            float cx = bx + c.getCol() * hucre + hucre / 2f;
            float cy = by + c.getRow() * hucre + hucre / 2f;
            float parlama = hucre * 0.9f;
            g2.setPaint(new RadialGradientPaint(cx, cy, parlama, new float[] {0f, 1f},
                    new Color[] {Tema.alfa(renk, (int) (150 * guc)), Tema.alfa(renk, 0)}));
            g2.fill(new Ellipse2D.Float(cx - parlama, cy - parlama, parlama * 2, parlama * 2));
            int ic = Math.max(1, Math.round(hucre * 0.2f));
            g2.setColor(Tema.alfa(renk, (int) (210 * guc)));
            g2.fillRoundRect(bx + c.getCol() * hucre + ic, by + c.getRow() * hucre + ic,
                    hucre - ic * 2, hucre - ic * 2, hucre / 2, hucre / 2);
        }
    }

    // ------------------------------------------------------------ Oyuncu

    private void oyuncuCiz(Graphics2D g2, int bx, int by, int hucre) {
        Oyuncu oyuncu = motor.getOyuncu();
        Cell konum = oyuncu.getMevcutHucre();
        Color renk = oyuncu instanceof YapayZekaOyuncu ? Tema.KIRMIZI : Tema.MAVI;
        float cx = bx + konum.getCol() * hucre + hucre / 2f;
        float cy = by + konum.getRow() * hucre + hucre / 2f;

        float parlama = hucre * 0.85f;
        g2.setPaint(new RadialGradientPaint(cx, cy, parlama, new float[] {0f, 1f},
                new Color[] {Tema.alfa(renk, 150), Tema.alfa(renk, 0)}));
        g2.fill(new Ellipse2D.Float(cx - parlama, cy - parlama, parlama * 2, parlama * 2));

        float halka = hucre * 0.38f;
        g2.setColor(Tema.alfa(renk, 120));
        g2.setStroke(new BasicStroke(Math.max(1.2f, hucre * 0.05f)));
        g2.draw(new Ellipse2D.Float(cx - halka, cy - halka, halka * 2, halka * 2));

        float cekirdek = hucre * 0.26f;
        g2.setPaint(new GradientPaint(cx - cekirdek, cy - cekirdek, Tema.karistir(renk, Color.WHITE, 0.5f),
                                      cx + cekirdek, cy + cekirdek, renk));
        g2.fill(new Ellipse2D.Float(cx - cekirdek, cy - cekirdek, cekirdek * 2, cekirdek * 2));

        float isik = cekirdek * 0.35f;
        g2.setColor(Tema.alfa(Color.WHITE, 200));
        g2.fill(new Ellipse2D.Float(cx - cekirdek * 0.45f - isik / 2, cy - cekirdek * 0.45f - isik / 2, isik, isik));
    }

    private void harfCiz(Graphics2D g2, String metin, int x, int y, int boyut, Color renk) {
        g2.setColor(renk);
        g2.setFont(Tema.font(Font.BOLD, Math.max(9, boyut / 2)));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (boyut - fm.stringWidth(metin)) / 2;
        int ty = y + ((boyut - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(metin, tx, ty);
    }
}

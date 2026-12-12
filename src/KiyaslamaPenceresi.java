import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Mevcut harita üzerinde BFS, DFS ve A* algoritmalarını çalıştırıp
 * yol uzunluğu, ziyaret edilen hücre, süre ve optimallik açısından
 * yan yana karşılaştıran karanlık temalı pencere.
 */
public class KiyaslamaPenceresi extends JDialog {
    private static final int ISINMA_TEKRARI = 3;
    private static final int OLCUM_TEKRARI = 15;

    /** Tek bir algoritmanın ölçüm sonucu. */
    public static final class Sonuc {
        public final String ad;
        public final Color renk;
        public final int yolAdimi;
        public final int ziyaret;
        public final double sureMs;
        public final boolean enKisa;
        public final boolean yolVar;

        Sonuc(String ad, Color renk, int yolAdimi, int ziyaret, double sureMs, boolean enKisa, boolean yolVar) {
            this.ad = ad;
            this.renk = renk;
            this.yolAdimi = yolAdimi;
            this.ziyaret = ziyaret;
            this.sureMs = sureMs;
            this.enKisa = enKisa;
            this.yolVar = yolVar;
        }
    }

    /** Üç algoritmayı aynı harita üzerinde ölçer (ısınma + ortalama süre). */
    public static List<Sonuc> olc(Labirent labirent) {
        List<Sonuc> sonuclar = new ArrayList<>();
        sonuclar.add(tekOlcum(labirent, "BFS", Tema.YESIL, BFSOyuncu::new));
        sonuclar.add(tekOlcum(labirent, "DFS", Tema.AMBER, DFSOyuncu::new));
        sonuclar.add(tekOlcum(labirent, "A*", Tema.MOR, AStarOyuncu::new));
        return sonuclar;
    }

    private static Sonuc tekOlcum(Labirent labirent, String ad, Color renk,
                                  Function<Cell, YapayZekaOyuncu> uretici) {
        YapayZekaOyuncu yz = uretici.apply(labirent.getBaslangic());
        for (int i = 0; i < ISINMA_TEKRARI; i++) {
            yz.hazirla(labirent);
        }
        long toplamNs = 0;
        for (int i = 0; i < OLCUM_TEKRARI; i++) {
            yz.hazirla(labirent);
            toplamNs += yz.getCozumSuresiNs();
        }
        double ortalamaMs = toplamNs / (double) OLCUM_TEKRARI / 1_000_000.0;
        boolean yolVar = yz.yolBulunduMu();
        int adim = yz.getYolAdimSayisi();
        return new Sonuc(ad, renk, adim, yz.getZiyaretEdilenler().size(), ortalamaMs,
                yolVar && adim == labirent.getEnKisaCozumUzunlugu(), yolVar);
    }

    public KiyaslamaPenceresi(JFrame sahip, Labirent labirent, String haritaAdi, boolean turkce) {
        super(sahip, turkce ? "Algoritma Kıyaslaması" : "Algorithm Comparison", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        List<Sonuc> sonuclar = olc(labirent);

        DesenliArkaPlan ana = new DesenliArkaPlan();
        ana.setLayout(new BorderLayout());
        ana.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        KartPanel kart = new KartPanel(24);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));

        JLabel baslik = Tema.etiket(turkce ? "Algoritma Kıyaslaması" : "Algorithm Comparison",
                Font.BOLD, 22, Tema.YAZI);
        JLabel altBaslik = Tema.etiket(haritaAdi + "  ·  " + labirent.getSatirSayisi() + "x"
                + labirent.getSutunSayisi() + "  ·  "
                + (turkce ? "Optimal yol: " : "Optimal path: ") + labirent.getEnKisaCozumUzunlugu()
                + (turkce ? " adım" : " steps"), Font.PLAIN, 13, Tema.YAZI_IKINCIL);
        kart.add(baslik);
        kart.add(Box.createRigidArea(new Dimension(0, 4)));
        kart.add(altBaslik);
        kart.add(Box.createRigidArea(new Dimension(0, 20)));

        String[] basliklar = turkce
                ? new String[] {"ALGORİTMA", "YOL ADIMI", "ZİYARET EDİLEN", "SÜRE (MS)", "EN KISA YOL?"}
                : new String[] {"ALGORITHM", "PATH STEPS", "VISITED CELLS", "TIME (MS)", "SHORTEST?"};
        JPanel baslikSatiri = new JPanel(new GridLayout(1, 5, 8, 0));
        baslikSatiri.setOpaque(false);
        baslikSatiri.setBorder(BorderFactory.createEmptyBorder(0, 14, 6, 14));
        for (String b : basliklar) {
            baslikSatiri.add(Tema.etiket(b, Font.BOLD, 11, Tema.YAZI_SONUK));
        }
        sabitGenislik(baslikSatiri, 640, 24);
        kart.add(baslikSatiri);

        int enAzZiyaret = Integer.MAX_VALUE;
        double enAzSure = Double.MAX_VALUE;
        int enCokZiyaret = 1;
        for (Sonuc s : sonuclar) {
            enAzZiyaret = Math.min(enAzZiyaret, s.ziyaret);
            enCokZiyaret = Math.max(enCokZiyaret, s.ziyaret);
            enAzSure = Math.min(enAzSure, s.sureMs);
        }

        for (Sonuc s : sonuclar) {
            kart.add(Box.createRigidArea(new Dimension(0, 8)));
            kart.add(satirOlustur(s, turkce, s.ziyaret == enAzZiyaret, s.sureMs == enAzSure, enCokZiyaret));
        }

        kart.add(Box.createRigidArea(new Dimension(0, 18)));
        JLabel not = Tema.etiket(turkce
                ? "Süre: " + ISINMA_TEKRARI + " ısınma + " + OLCUM_TEKRARI + " ölçüm ortalaması  ·  Yeşil = en iyi değer"
                : "Time: average of " + OLCUM_TEKRARI + " runs after " + ISINMA_TEKRARI + " warm-ups  ·  Green = best value",
                Font.PLAIN, 12, Tema.YAZI_SONUK);
        kart.add(not);
        kart.add(Box.createRigidArea(new Dimension(0, 6)));
        kart.add(Tema.etiket(turkce
                ? "BFS ve A* her zaman en kısa yolu bulur; A* Manhattan sezgiseliyle daha az hücre gezer."
                : "BFS and A* always find the shortest path; A* explores fewer cells (Manhattan heuristic).",
                Font.PLAIN, 12, Tema.YAZI_IKINCIL));
        kart.add(Box.createRigidArea(new Dimension(0, 2)));
        kart.add(Tema.etiket(turkce
                ? "DFS bir yolu sonuna kadar dener; en kısa yolu garanti etmez."
                : "DFS follows one branch to the end; it does not guarantee the shortest path.",
                Font.PLAIN, 12, Tema.YAZI_IKINCIL));
        kart.add(Box.createRigidArea(new Dimension(0, 18)));

        ModernButon kapat = new ModernButon(turkce ? "Kapat" : "Close", Tema.MAVI, ModernButon.Stil.DOLU);
        kapat.setAlignmentX(Component.CENTER_ALIGNMENT);
        kapat.setYaricap(14);
        Dimension kb = new Dimension(200, 44);
        kapat.setPreferredSize(kb);
        kapat.setMaximumSize(kb);
        kapat.addActionListener(e -> dispose());
        kart.add(kapat);

        ana.add(kart, BorderLayout.CENTER);
        setContentPane(ana);
        getRootPane().setDefaultButton(kapat);
        pack();
        setResizable(false);
        setLocationRelativeTo(sahip);
    }

    private JPanel satirOlustur(Sonuc s, boolean turkce, boolean enAzZiyaret, boolean enHizli, int enCokZiyaret) {
        JPanel satir = new JPanel(new GridLayout(1, 5, 8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.kaliteliCizim(g2);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Tema.KART_KOYU);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.setColor(Tema.alfa(s.renk, 110));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.setColor(s.renk);
                g2.fillRoundRect(0, 12, 4, h - 24, 4, 4);
                // Ziyaret edilen hücre oranını gösteren ince çubuk (alt kenar)
                int cubukW = (int) Math.round((w - 28) * (s.ziyaret / (double) enCokZiyaret));
                g2.setColor(Tema.alfa(s.renk, 50));
                g2.fillRoundRect(14, h - 9, w - 28, 4, 4, 4);
                g2.setColor(Tema.alfa(s.renk, 190));
                g2.fillRoundRect(14, h - 9, cubukW, 4, 4, 4);
                g2.dispose();
            }
        };
        satir.setOpaque(false);
        satir.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));

        JLabel ad = Tema.etiket(s.ad, Font.BOLD, 17, Tema.karistir(s.renk, Color.WHITE, 0.3));
        ad.setIcon(new NoktaIkonu(s.renk));
        ad.setIconTextGap(8);
        satir.add(ad);
        satir.add(Tema.etiket(s.yolVar ? String.valueOf(s.yolAdimi) : "—", Font.BOLD, 17, Tema.YAZI));
        satir.add(Tema.etiket(String.valueOf(s.ziyaret), Font.BOLD, 17, enAzZiyaret ? Tema.YESIL : Tema.YAZI));
        satir.add(Tema.etiket(String.format(Locale.US, "%.3f", s.sureMs), Font.BOLD, 17,
                enHizli ? Tema.YESIL : Tema.YAZI));
        JLabel enKisa = Tema.etiket(s.enKisa ? (turkce ? "Evet" : "Yes") : (turkce ? "Hayır" : "No"),
                Font.BOLD, 15, s.enKisa ? Tema.YESIL : Tema.KIRMIZI);
        satir.add(enKisa);
        sabitGenislik(satir, 640, 58);
        return satir;
    }

    private static void sabitGenislik(JComponent c, int w, int h) {
        Dimension d = new Dimension(w, h);
        c.setPreferredSize(d);
        c.setMaximumSize(d);
        c.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    /** Algoritma adının yanındaki renkli nokta. */
    private static final class NoktaIkonu implements javax.swing.Icon {
        private final Color renk;

        NoktaIkonu(Color renk) {
            this.renk = renk;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.kaliteliCizim(g2);
            g2.setColor(Tema.alfa(renk, 70));
            g2.fillOval(x, y, 14, 14);
            g2.setColor(renk);
            g2.fillOval(x + 3, y + 3, 8, 8);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }
}

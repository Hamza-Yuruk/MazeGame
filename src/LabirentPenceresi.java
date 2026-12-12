import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class LabirentPenceresi extends JFrame {
    private static final String EKRAN_MENU = "MENU";
    private static final String EKRAN_LEVEL = "LEVEL";
    private static final String EKRAN_OYUN = "OYUN";
    private static final String EKRAN_BASARI = "BASARI";

    private static final int TOPLAM_SEVIYE = 10;
    /** Seviye numarası 0 = Klasik Harita (sabit 11x11, test haritası). */
    private static final int KLASIK_SEVIYE = 0;

    private static final int MOD_INSAN = 0;
    private static final int MOD_BFS = 1;
    private static final int MOD_DFS = 2;
    private static final int MOD_ASTAR = 3;
    private static final Color[] MOD_RENKLERI = {Tema.MAVI, Tema.YESIL, Tema.AMBER, Tema.MOR};

    /** 1x hızda bir animasyon tikinin süresi (ms): her tikte tek hücre ilerler. */
    private static final int TEMEL_GECIKME_MS = 20;
    private static final double[] HIZLAR = {0.5, 1.0, 2.0, 4.0};
    private static final String[] HIZ_ETIKETLERI = {"0.5x", "1x", "2x", "4x"};

    private static final int IPUCU_HAKKI = 3;
    private static final int IPUCU_ADIM = 4;

    private static final String[] ZORLUK_TR = {
        "Çok Kolay", "Kolay", "Kolay+", "Orta", "Orta+", "Zor", "Zor+", "Çok Zor", "Uzman", "Usta"
    };
    private static final String[] ZORLUK_EN = {
        "Very Easy", "Easy", "Easy+", "Medium", "Medium+", "Hard", "Hard+", "Very Hard", "Expert", "Master"
    };

    private final CardLayout kartDuzeni = new CardLayout();
    private final JPanel anaKonteyner = new JPanel(kartDuzeni);

    private final IlerlemeKaydi ilerleme = new IlerlemeKaydi();
    private final OyunMotoru motor;
    private final LabirentPaneli labirentPaneli;
    private final Timer animasyonZamanlayici;
    private final Timer sureZamanlayici;

    private int mevcutSeviye;
    private boolean turkce = true;
    private String aktifEkran = EKRAN_MENU;
    private int gosterilenZiyaret;
    private int hizIndeksi = 1;

    // İnsan modu durumu
    private long insanBaslangicMs = -1;
    private long insanBitisMs = -1;
    private int kalanIpucu = IPUCU_HAKKI;

    // Son tamamlanan seviyenin özeti (başarı ekranı)
    private int sonSeviye;
    private int sonAdim;
    private int sonOptimal;
    private long sonSureMs;
    private int sonYildiz;
    private boolean sonRekor;

    // Ana menü
    private JLabel menuMarkaLabel;
    private JLabel menuSloganLabel;
    private StatRozeti menuSeviyeRozeti;
    private StatRozeti menuYildizRozeti;
    private ModernButon baslaButon;
    private ModernButon levelSecButon;
    private ModernButon cikisButon;
    private ModernButon menuDilButon;

    // Level seçme
    private JLabel levelBaslikLabel;
    private JLabel levelAltBaslikLabel;
    private StatRozeti levelYildizRozeti;
    private final SeviyeKarti[] seviyeKartlari = new SeviyeKarti[TOPLAM_SEVIYE];
    private SeviyeKarti klasikKarti;
    private ModernButon levelGeriButon;

    // Oyun ekranı
    private JLabel oyunBaslikLabel;
    private JLabel oyunAltBaslikLabel;
    private ModernButon oyunSifirlaButon;
    private ModernButon yeniHaritaButon;
    private ModernButon kiyaslaButon;
    private ModernButon oyunMenuButon;
    private ModernButon oyunDilButon;
    private ModSecici modSecici;
    private final CardLayout kontrolDuzeni = new CardLayout();
    private JPanel kontrolKartlari;
    private JLabel hizLabel;
    private ModSecici hizSecici;
    private ModernButon aiCalistirButon;
    private ModernButon anlikCozButon;
    private ModernButon ipucuButon;
    private ModernButon sisButon;
    private StatRozeti rozetMod;
    private StatRozeti rozetAdim;
    private StatRozeti rozetZiyaret;
    private StatRozeti rozetSure;
    private StatRozeti rozetEk;
    private JLabel lejantBaslangic;
    private JLabel lejantCikis;
    private JLabel lejantKesif;
    private JLabel lejantRota;
    private JLabel oyunIpucuLabel;

    // Başarı ekranı
    private KutlamaPaneli kutlamaPaneli;
    private YildizGostergesi basariYildizlari;
    private JLabel basariBaslikLabel;
    private JLabel basariDetayLabel;
    private JLabel basariKiyasLabel;
    private JLabel basariSureBaslik;
    private JLabel basariSureDeger;
    private JLabel basariAdimBaslik;
    private JLabel basariAdimDeger;
    private JLabel basariOptimalBaslik;
    private JLabel basariOptimalDeger;
    private JLabel basariYildizBaslik;
    private JLabel basariYildizDeger;
    private ModernButon devamEtButon;
    private ModernButon basariMenuButon;

    public LabirentPenceresi() {
        mevcutSeviye = kayitliSeviye();
        this.motor = new OyunMotoru(seviyeSablonuGetir(mevcutSeviye));
        this.labirentPaneli = new LabirentPaneli(motor);
        this.animasyonZamanlayici = new Timer(gecikmeHesapla(), e -> animasyonAdimi());
        this.sureZamanlayici = new Timer(250, e -> sureRozetiniGuncelle());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 900));
        getContentPane().setBackground(Tema.ARKA);
        anaKonteyner.setBackground(Tema.ARKA);

        anaKonteyner.add(menuEkraniOlustur(), EKRAN_MENU);
        anaKonteyner.add(levelSecmeEkraniOlustur(), EKRAN_LEVEL);
        anaKonteyner.add(oyunEkraniOlustur(), EKRAN_OYUN);
        anaKonteyner.add(basariEkraniOlustur(), EKRAN_BASARI);

        add(anaKonteyner);
        klavyeKontrolleriniBagla();
        diliGuncelle();

        pack();
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- Seviyeler

    /** Seviye 1&2: 11x11, 3&4: 15x15, 5&6: 19x19, 7&8: 23x23, 9&10: 27x27. */
    private static int seviyeBoyutu(int seviye) {
        if (seviye == KLASIK_SEVIYE) {
            return 11;
        }
        return 11 + ((seviye - 1) / 2) * 4;
    }

    /** Tek seviyeler dengeli, çift seviyeler daha yanıltıcı / uzun çözümlü profil kullanır. */
    private Sablon seviyeSablonuGetir(int seviye) {
        if (seviye == KLASIK_SEVIYE) {
            return new KlasikLab();
        }
        int boyut = seviyeBoyutu(seviye);
        String ad = "Level " + seviye;
        return seviye % 2 == 1 ? RastgeleLab.dengeli(boyut, ad) : RastgeleLab.yaniltici(boyut, ad);
    }

    private int kayitliSeviye() {
        return Math.max(1, Math.min(TOPLAM_SEVIYE, ilerleme.mevcutSeviye(1)));
    }

    private String seviyeBoyutuGetir(int seviye) {
        int b = seviyeBoyutu(seviye);
        return b + "x" + b;
    }

    private String seviyeAdiGetir(int seviye) {
        if (seviye == KLASIK_SEVIYE) {
            return turkce ? "Klasik Harita" : "Classic Map";
        }
        return (turkce ? "Seviye " : "Level ") + seviye;
    }

    private String seviyeZorlukGetir(int seviye) {
        if (seviye == KLASIK_SEVIYE) {
            return "Test";
        }
        return (turkce ? ZORLUK_TR : ZORLUK_EN)[seviye - 1];
    }

    private String seviyeProfiliGetir(int seviye) {
        if (seviye == KLASIK_SEVIYE) {
            return turkce ? "Sabit tasarım" : "Fixed layout";
        }
        if (seviye % 2 == 1) {
            return turkce ? "Dengeli" : "Balanced";
        }
        return turkce ? "Yanıltıcı" : "Tricky";
    }

    private Color seviyeRengiGetir(int seviye) {
        return seviye == KLASIK_SEVIYE ? Tema.MAVI : Tema.zorlukRengi(seviye);
    }

    // ---------------------------------------------------------------- Ana menü

    private JPanel menuEkraniOlustur() {
        DesenliArkaPlan ana = new DesenliArkaPlan();
        ana.setLayout(new BorderLayout());

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);
        ustBar.setBorder(BorderFactory.createEmptyBorder(20, 26, 0, 26));
        menuMarkaLabel = Tema.etiket("", Font.BOLD, 17, Tema.YAZI);
        menuMarkaLabel.setIcon(new LejantIkonu(LejantIkonu.Tur.LOGO, 28));
        menuMarkaLabel.setIconTextGap(10);
        menuDilButon = kucukButon(Tema.KENAR, ModernButon.Stil.IKINCIL);
        menuDilButon.addActionListener(e -> diliDegistir());
        ustBar.add(menuMarkaLabel, BorderLayout.WEST);
        ustBar.add(menuDilButon, BorderLayout.EAST);
        ana.add(ustBar, BorderLayout.NORTH);

        KartPanel kart = new KartPanel(34);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));

        menuSloganLabel = Tema.etiket("", Font.PLAIN, 13, Tema.YAZI_IKINCIL);

        // 1) Mevcut seviye + toplam yıldız rozetleri
        menuSeviyeRozeti = new StatRozeti(Tema.YESIL);
        menuYildizRozeti = new StatRozeti(Tema.ALTIN);
        menuYildizRozeti.setYildizIkonu(true);
        JPanel rozetSatiri = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        rozetSatiri.setOpaque(false);
        rozetSatiri.add(menuSeviyeRozeti);
        rozetSatiri.add(menuYildizRozeti);
        rozetSatiri.setAlignmentX(Component.CENTER_ALIGNMENT);
        rozetSatiri.setMaximumSize(new Dimension(560, 32));

        // 2) Başla  3) Level Seç  4) Çıkış
        baslaButon = buyukButon(Tema.MAVI, ModernButon.Stil.DOLU, 320);
        baslaButon.addActionListener(e -> seviyeyiBaslat(mevcutSeviye));
        levelSecButon = buyukButon(Tema.KENAR, ModernButon.Stil.IKINCIL, 320);
        levelSecButon.addActionListener(e -> ekranGoster(EKRAN_LEVEL));
        cikisButon = buyukButon(Tema.KIRMIZI, ModernButon.Stil.DOLU, 320);
        cikisButon.addActionListener(e -> System.exit(0));

        kart.add(menuSloganLabel);
        kart.add(Box.createRigidArea(new Dimension(0, 16)));
        kart.add(rozetSatiri);
        kart.add(Box.createRigidArea(new Dimension(0, 28)));
        kart.add(baslaButon);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(levelSecButon);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(cikisButon);

        JPanel ortalayici = new JPanel(new GridBagLayout());
        ortalayici.setOpaque(false);
        ortalayici.add(kart);
        ana.add(ortalayici, BorderLayout.CENTER);
        return ana;
    }

    // ---------------------------------------------------------------- Level seçme

    private JPanel levelSecmeEkraniOlustur() {
        DesenliArkaPlan ana = new DesenliArkaPlan();
        ana.setLayout(new GridBagLayout());

        final int ikiSutunGenislik = SeviyeKarti.VARSAYILAN_GENISLIK * 2 + 14;

        JPanel kutu = new JPanel();
        kutu.setOpaque(false);
        kutu.setLayout(new BoxLayout(kutu, BoxLayout.Y_AXIS));

        levelBaslikLabel = Tema.etiket("", Font.BOLD, 26, Tema.YAZI);
        levelAltBaslikLabel = Tema.etiket("", Font.PLAIN, 14, Tema.YAZI_IKINCIL);
        levelYildizRozeti = new StatRozeti(Tema.ALTIN);
        levelYildizRozeti.setYildizIkonu(true);
        kutu.add(levelBaslikLabel);
        kutu.add(Box.createRigidArea(new Dimension(0, 6)));
        kutu.add(levelAltBaslikLabel);
        kutu.add(Box.createRigidArea(new Dimension(0, 12)));
        kutu.add(levelYildizRozeti);
        kutu.add(Box.createRigidArea(new Dimension(0, 20)));

        // 2 sütun × 5 satır: her satırda aynı boyuttaki iki seviye (tek | çift)
        JPanel izgara = new JPanel(new GridLayout(5, 2, 14, 10));
        izgara.setOpaque(false);
        for (int i = 0; i < TOPLAM_SEVIYE; i++) {
            final int seviye = i + 1;
            SeviyeKarti kart = new SeviyeKarti(String.valueOf(seviye), Tema.zorlukRengi(seviye));
            kart.addActionListener(e -> seviyeyiBaslat(seviye));
            seviyeKartlari[i] = kart;
            izgara.add(kart);
        }
        Dimension izgaraBoyut = new Dimension(ikiSutunGenislik, SeviyeKarti.YUKSEKLIK * 5 + 10 * 4);
        izgara.setPreferredSize(izgaraBoyut);
        izgara.setMaximumSize(izgaraBoyut);
        izgara.setAlignmentX(Component.CENTER_ALIGNMENT);
        kutu.add(izgara);

        kutu.add(Box.createRigidArea(new Dimension(0, 14)));
        klasikKarti = new SeviyeKarti("K", Tema.MAVI, ikiSutunGenislik);
        klasikKarti.addActionListener(e -> seviyeyiBaslat(KLASIK_SEVIYE));
        kutu.add(klasikKarti);

        kutu.add(Box.createRigidArea(new Dimension(0, 20)));
        levelGeriButon = buyukButon(Tema.KENAR, ModernButon.Stil.IKINCIL, 340);
        levelGeriButon.addActionListener(e -> ekranGoster(EKRAN_MENU));
        kutu.add(levelGeriButon);

        ana.add(kutu);
        return ana;
    }

    // ---------------------------------------------------------------- Oyun ekranı

    private JPanel oyunEkraniOlustur() {
        JPanel ana = new JPanel(new BorderLayout());
        ana.setBackground(Tema.ARKA);

        // ---- Üst bar (iki şerit)
        JPanel ustBar = seritOlustur(true);
        ustBar.setLayout(new BoxLayout(ustBar, BoxLayout.Y_AXIS));
        ustBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        // 1. şerit: başlık + genel butonlar
        JPanel satir1 = new JPanel(new BorderLayout(16, 0));
        satir1.setOpaque(false);

        JPanel baslikKutusu = new JPanel();
        baslikKutusu.setOpaque(false);
        baslikKutusu.setLayout(new BoxLayout(baslikKutusu, BoxLayout.Y_AXIS));
        oyunBaslikLabel = Tema.etiket("", Font.BOLD, 19, Tema.YAZI);
        oyunAltBaslikLabel = Tema.etiket("", Font.PLAIN, 12, Tema.YAZI_IKINCIL);
        solaHizala(oyunBaslikLabel);
        solaHizala(oyunAltBaslikLabel);
        baslikKutusu.add(oyunBaslikLabel);
        baslikKutusu.add(Box.createRigidArea(new Dimension(0, 2)));
        baslikKutusu.add(oyunAltBaslikLabel);

        oyunSifirlaButon = kucukButon(Tema.KENAR, ModernButon.Stil.IKINCIL);
        oyunSifirlaButon.addActionListener(e -> {
            animasyonuDurdur();
            motor.sifirla();
            kalanIpucu = IPUCU_HAKKI;
            turuSifirla();
        });
        yeniHaritaButon = kucukButon(Tema.YESIL, ModernButon.Stil.DOLU);
        yeniHaritaButon.addActionListener(e -> yeniHaritaUret());
        kiyaslaButon = kucukButon(Tema.MOR, ModernButon.Stil.DOLU);
        kiyaslaButon.addActionListener(e -> kiyaslamaAc());
        oyunMenuButon = kucukButon(Tema.KENAR, ModernButon.Stil.IKINCIL);
        oyunMenuButon.addActionListener(e -> ekranGoster(EKRAN_MENU));
        oyunDilButon = kucukButon(Tema.KENAR, ModernButon.Stil.IKINCIL);
        oyunDilButon.addActionListener(e -> diliDegistir());

        JPanel genelButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        genelButonlar.setOpaque(false);
        genelButonlar.add(oyunSifirlaButon);
        genelButonlar.add(yeniHaritaButon);
        genelButonlar.add(kiyaslaButon);
        genelButonlar.add(oyunMenuButon);
        genelButonlar.add(oyunDilButon);

        satir1.add(baslikKutusu, BorderLayout.WEST);
        satir1.add(genelButonlar, BorderLayout.EAST);

        // 2. şerit: 4 seçenekli mod seçici + moda göre değişen kontroller
        JPanel satir2 = new JPanel(new BorderLayout(16, 0));
        satir2.setOpaque(false);

        modSecici = new ModSecici(MOD_RENKLERI);
        modSecici.setDinleyici(this::modDegistir);
        JPanel modKutusu = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        modKutusu.setOpaque(false);
        modKutusu.add(modSecici);

        // AI kontrolleri: hız seçici + çalıştır + anlık çöz
        hizLabel = Tema.etiket("", Font.BOLD, 11, Tema.YAZI_SONUK);
        Color[] hizRenkleri = new Color[HIZLAR.length];
        Arrays.fill(hizRenkleri, Tema.TURKUAZ);
        hizSecici = new ModSecici(hizRenkleri);
        hizSecici.kompaktYap();
        hizSecici.setMetinler(HIZ_ETIKETLERI);
        hizSecici.setSeciliIndeks(hizIndeksi);
        hizSecici.setDinleyici(this::hizDegistir);
        aiCalistirButon = kucukButon(Tema.MAVI, ModernButon.Stil.DOLU);
        aiCalistirButon.addActionListener(e -> yapayZekayiAnimasyonlaCalistir());
        anlikCozButon = kucukButon(Tema.KENAR, ModernButon.Stil.IKINCIL);
        anlikCozButon.addActionListener(e -> yapayZekayiAnlikCoz());

        JPanel aiKontrolleri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        aiKontrolleri.setOpaque(false);
        aiKontrolleri.add(hizLabel);
        aiKontrolleri.add(hizSecici);
        aiKontrolleri.add(aiCalistirButon);
        aiKontrolleri.add(anlikCozButon);

        // İnsan kontrolleri: ipucu + sis modu
        ipucuButon = kucukButon(Tema.ALTIN, ModernButon.Stil.DOLU);
        ipucuButon.addActionListener(e -> ipucuKullan());
        sisButon = kucukButon(Tema.TURKUAZ, ModernButon.Stil.IKINCIL);
        sisButon.addActionListener(e -> sisModuDegistir());

        JPanel insanKontrolleri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        insanKontrolleri.setOpaque(false);
        insanKontrolleri.add(ipucuButon);
        insanKontrolleri.add(sisButon);

        kontrolKartlari = new JPanel(kontrolDuzeni);
        kontrolKartlari.setOpaque(false);
        kontrolKartlari.add(insanKontrolleri, "INSAN");
        kontrolKartlari.add(aiKontrolleri, "AI");

        satir2.add(modKutusu, BorderLayout.WEST);
        satir2.add(kontrolKartlari, BorderLayout.EAST);

        ustBar.add(satir1);
        ustBar.add(Box.createRigidArea(new Dimension(0, 10)));
        ustBar.add(satir2);

        // ---- Alt bar (iki şerit): istatistik rozetleri + lejant / kısayollar
        JPanel altBar = seritOlustur(false);
        altBar.setLayout(new BoxLayout(altBar, BoxLayout.Y_AXIS));
        altBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel rozetSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rozetSatiri.setOpaque(false);
        rozetMod = new StatRozeti(Tema.MAVI);
        rozetAdim = new StatRozeti(Tema.ALTIN);
        rozetZiyaret = new StatRozeti(Tema.TURKUAZ);
        rozetSure = new StatRozeti(Tema.KIRMIZI);
        rozetEk = new StatRozeti(Tema.ALTIN);
        rozetSatiri.add(rozetMod);
        rozetSatiri.add(rozetAdim);
        rozetSatiri.add(rozetZiyaret);
        rozetSatiri.add(rozetSure);
        rozetSatiri.add(rozetEk);

        JPanel lejantSatiri = new JPanel(new BorderLayout(12, 0));
        lejantSatiri.setOpaque(false);
        JPanel lejantlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        lejantlar.setOpaque(false);
        lejantBaslangic = lejantOlustur(LejantIkonu.Tur.BASLANGIC);
        lejantCikis = lejantOlustur(LejantIkonu.Tur.CIKIS);
        lejantKesif = lejantOlustur(LejantIkonu.Tur.KESIF);
        lejantRota = lejantOlustur(LejantIkonu.Tur.ROTA);
        lejantlar.add(lejantBaslangic);
        lejantlar.add(lejantCikis);
        lejantlar.add(lejantKesif);
        lejantlar.add(lejantRota);
        oyunIpucuLabel = Tema.etiket("", Font.PLAIN, 12, Tema.YAZI_SONUK);
        oyunIpucuLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        lejantSatiri.add(lejantlar, BorderLayout.WEST);
        lejantSatiri.add(oyunIpucuLabel, BorderLayout.EAST);

        altBar.add(rozetSatiri);
        altBar.add(Box.createRigidArea(new Dimension(0, 8)));
        altBar.add(lejantSatiri);

        ana.add(ustBar, BorderLayout.NORTH);
        ana.add(labirentPaneli, BorderLayout.CENTER);
        ana.add(altBar, BorderLayout.SOUTH);
        return ana;
    }

    // ---------------------------------------------------------------- Başarı ekranı

    private JPanel basariEkraniOlustur() {
        kutlamaPaneli = new KutlamaPaneli();
        kutlamaPaneli.setLayout(new GridBagLayout());

        KartPanel kart = new KartPanel(32);
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));

        basariBaslikLabel = Tema.etiket("", Font.BOLD, 26, Tema.YESIL);
        basariDetayLabel = Tema.etiket("", Font.PLAIN, 14, Tema.YAZI_IKINCIL);
        basariYildizlari = new YildizGostergesi(54);
        basariKiyasLabel = Tema.etiket("", Font.BOLD, 13, Tema.YAZI);

        // Özet kartı: Süre · Adım · Optimal · Yıldız
        KartPanel ozet = new KartPanel(14, Tema.KART_KOYU, false, 18);
        ozet.setLayout(new GridLayout(1, 4, 12, 0));
        ozet.setAlignmentX(Component.CENTER_ALIGNMENT);
        basariSureBaslik = Tema.etiket("", Font.BOLD, 11, Tema.YAZI_SONUK);
        basariSureDeger = Tema.etiket("", Font.BOLD, 20, Tema.TURKUAZ);
        basariAdimBaslik = Tema.etiket("", Font.BOLD, 11, Tema.YAZI_SONUK);
        basariAdimDeger = Tema.etiket("", Font.BOLD, 20, Tema.AMBER);
        basariOptimalBaslik = Tema.etiket("", Font.BOLD, 11, Tema.YAZI_SONUK);
        basariOptimalDeger = Tema.etiket("", Font.BOLD, 20, Tema.YESIL);
        basariYildizBaslik = Tema.etiket("", Font.BOLD, 11, Tema.YAZI_SONUK);
        basariYildizDeger = Tema.etiket("", Font.BOLD, 20, Tema.ALTIN);
        ozet.add(istatistikSutunu(basariSureBaslik, basariSureDeger));
        ozet.add(istatistikSutunu(basariAdimBaslik, basariAdimDeger));
        ozet.add(istatistikSutunu(basariOptimalBaslik, basariOptimalDeger));
        ozet.add(istatistikSutunu(basariYildizBaslik, basariYildizDeger));
        Dimension ozetBoyut = new Dimension(460, 84);
        ozet.setMaximumSize(ozetBoyut);
        ozet.setPreferredSize(ozetBoyut);

        devamEtButon = buyukButon(Tema.YESIL, ModernButon.Stil.DOLU, 360);
        devamEtButon.addActionListener(e -> seviyeyiBaslat(sonrakiSeviye()));
        basariMenuButon = buyukButon(Tema.KENAR, ModernButon.Stil.IKINCIL, 360);
        basariMenuButon.addActionListener(e -> {
            // Ana menüdeki "Başla" bir sonraki seviyeyi açsın (son seviyede kalır)
            if (mevcutSeviye != TOPLAM_SEVIYE) {
                mevcutSeviye = sonrakiSeviye();
            }
            ekranGoster(EKRAN_MENU);
        });

        kart.add(new BasariIkonu(84));
        kart.add(Box.createRigidArea(new Dimension(0, 8)));
        kart.add(basariBaslikLabel);
        kart.add(Box.createRigidArea(new Dimension(0, 4)));
        kart.add(basariDetayLabel);
        kart.add(Box.createRigidArea(new Dimension(0, 12)));
        kart.add(basariYildizlari);
        kart.add(Box.createRigidArea(new Dimension(0, 6)));
        kart.add(basariKiyasLabel);
        kart.add(Box.createRigidArea(new Dimension(0, 16)));
        kart.add(ozet);
        kart.add(Box.createRigidArea(new Dimension(0, 22)));
        kart.add(devamEtButon);
        kart.add(Box.createRigidArea(new Dimension(0, 10)));
        kart.add(basariMenuButon);

        kutlamaPaneli.add(kart);
        return kutlamaPaneli;
    }

    private JPanel istatistikSutunu(JLabel baslik, JLabel deger) {
        JPanel sutun = new JPanel();
        sutun.setOpaque(false);
        sutun.setLayout(new BoxLayout(sutun, BoxLayout.Y_AXIS));
        sutun.add(Box.createVerticalGlue());
        sutun.add(baslik);
        sutun.add(Box.createRigidArea(new Dimension(0, 4)));
        sutun.add(deger);
        sutun.add(Box.createVerticalGlue());
        return sutun;
    }

    // ---------------------------------------------------------------- Oyun akışı

    /** Klasik haritadan sonra kayıtlı seviyeye; 10'dan sonra 1'e döner. */
    private int sonrakiSeviye() {
        if (mevcutSeviye == KLASIK_SEVIYE) {
            return kayitliSeviye();
        }
        return mevcutSeviye < TOPLAM_SEVIYE ? mevcutSeviye + 1 : 1;
    }

    private void seviyeyiBaslat(int seviye) {
        animasyonuDurdur();
        mevcutSeviye = seviye;
        if (seviye != KLASIK_SEVIYE) {
            ilerleme.mevcutSeviyeKaydet(seviye);
        }
        motor.labirentYukle(seviyeSablonuGetir(seviye));
        kalanIpucu = IPUCU_HAKKI;
        turuSifirla();
        ekranGoster(EKRAN_OYUN);
    }

    private void yeniHaritaUret() {
        animasyonuDurdur();
        motor.labirentYukle(seviyeSablonuGetir(mevcutSeviye));
        kalanIpucu = IPUCU_HAKKI;
        turuSifirla();
    }

    /** Animasyon, süre ve ipucu parıltısını temizler (oyuncu konumu motor tarafından sıfırlanır). */
    private void turuSifirla() {
        labirentPaneli.animasyonuTemizle();
        labirentPaneli.ipucuTemizle();
        gosterilenZiyaret = 0;
        insanBaslangicMs = -1;
        insanBitisMs = -1;
        sureZamanlayici.stop();
        oyunBilgisiniGuncelle();
        labirentPaneli.repaint();
    }

    private void ekranGoster(String ekran) {
        if (!EKRAN_OYUN.equals(ekran)) {
            animasyonuDurdur();
            sureZamanlayici.stop();
        }
        if (EKRAN_BASARI.equals(ekran)) {
            kutlamaPaneli.baslat();
            basariYildizlari.animasyonuBaslat();
        } else {
            kutlamaPaneli.durdur();
            basariYildizlari.animasyonuDurdur();
        }
        aktifEkran = ekran;
        diliGuncelle();
        kartDuzeni.show(anaKonteyner, ekran);
    }

    private void modDegistir(int mod) {
        animasyonuDurdur();
        Cell baslangic = motor.getLabirent().getBaslangic();
        switch (mod) {
            case MOD_BFS:   motor.oyuncuSec(new BFSOyuncu(baslangic)); break;
            case MOD_DFS:   motor.oyuncuSec(new DFSOyuncu(baslangic)); break;
            case MOD_ASTAR: motor.oyuncuSec(new AStarOyuncu(baslangic)); break;
            default:        motor.oyuncuSec(new InsanOyuncu(baslangic)); break;
        }
        turuSifirla();
        diliGuncelle();
    }

    private void kiyaslamaAc() {
        KiyaslamaPenceresi pencere = new KiyaslamaPenceresi(this, motor.getLabirent(),
                seviyeAdiGetir(mevcutSeviye), turkce);
        pencere.setVisible(true);
    }

    // ---------------------------------------------------------------- İnsan modu: süre, ipucu, sis, yıldız

    private long gecenSureMs() {
        if (insanBaslangicMs < 0) {
            return 0;
        }
        long bitis = insanBitisMs >= 0 ? insanBitisMs : System.currentTimeMillis();
        return bitis - insanBaslangicMs;
    }

    private void sureRozetiniGuncelle() {
        if (!motor.yapayZekaModundaMi()) {
            rozetSure.setIcerik(turkce ? "SÜRE" : "TIME", Tema.sureBicimle(gecenSureMs()));
        }
    }

    private boolean insanOynayabilirMi() {
        return EKRAN_OYUN.equals(aktifEkran) && !motor.oyunBittiMi()
                && motor.getOyuncu() instanceof InsanOyuncu;
    }

    /** Bulunulan kareden çıkışa BFS en kısa yolunun ilk 4 adımını 2 sn parlatır. */
    private void ipucuKullan() {
        if (!insanOynayabilirMi() || kalanIpucu <= 0 || labirentPaneli.ipucuAktifMi()) {
            return;
        }
        Labirent lab = motor.getLabirent();
        List<Cell> yol = lab.enKisaYol(motor.getOyuncu().getMevcutHucre(), lab.getCikis());
        if (yol.size() < 2) {
            return;
        }
        kalanIpucu--;
        labirentPaneli.ipucuGoster(yol.subList(1, Math.min(yol.size(), 1 + IPUCU_ADIM)));
        oyunBilgisiniGuncelle();
    }

    private void sisModuDegistir() {
        if (!(motor.getOyuncu() instanceof InsanOyuncu) || !EKRAN_OYUN.equals(aktifEkran)) {
            return;
        }
        labirentPaneli.setSisModu(!labirentPaneli.isSisModu());
        oyunBilgisiniGuncelle();
    }

    private void insanKazandi() {
        insanBitisMs = System.currentTimeMillis();
        if (insanBaslangicMs < 0) {
            insanBaslangicMs = insanBitisMs;
        }
        sureZamanlayici.stop();
        labirentPaneli.ipucuTemizle();

        sonSeviye = mevcutSeviye;
        sonAdim = motor.getOyuncu().getAdimSayisi();
        sonOptimal = motor.getLabirent().getEnKisaCozumUzunlugu();
        sonSureMs = gecenSureMs();
        sonYildiz = IlerlemeKaydi.yildizHesapla(sonAdim, sonOptimal);
        sonRekor = ilerleme.sonucKaydet(mevcutSeviye, sonYildiz, sonAdim);
        if (mevcutSeviye != KLASIK_SEVIYE && mevcutSeviye < TOPLAM_SEVIYE) {
            ilerleme.mevcutSeviyeKaydet(mevcutSeviye + 1);
        }
        basariYildizlari.setYildiz(sonYildiz);
        ekranGoster(EKRAN_BASARI);
    }

    // ---------------------------------------------------------------- Yapay zekâ

    private int gecikmeHesapla() {
        return (int) Math.max(1, Math.round(TEMEL_GECIKME_MS / HIZLAR[hizIndeksi]));
    }

    /** Animasyon çalışırken bile anında uygulanır. */
    private void hizDegistir(int indeks) {
        hizIndeksi = indeks;
        animasyonZamanlayici.setDelay(gecikmeHesapla());
        animasyonZamanlayici.setInitialDelay(gecikmeHesapla());
    }

    private void yapayZekayiAnimasyonlaCalistir() {
        animasyonuDurdur();
        motor.sifirla();
        YapayZekaOyuncu yz = motor.yapayZekayiHazirla();
        if (yz == null) {
            return;
        }
        gosterilenZiyaret = 0;
        labirentPaneli.setAnimasyonIlerlemesi(0, 0);
        oyunBilgisiniGuncelle();
        animasyonZamanlayici.setDelay(gecikmeHesapla());
        animasyonZamanlayici.start();
    }

    private void yapayZekayiAnlikCoz() {
        animasyonuDurdur();
        motor.sifirla();
        YapayZekaOyuncu yz = motor.yapayZekayiHazirla();
        if (yz == null) {
            return;
        }
        int toplamAdim = yz.getYolAdimSayisi();
        for (int i = 0; i < toplamAdim && !motor.oyunBittiMi(); i++) {
            motor.adimAt();
        }
        gosterilenZiyaret = yz.getZiyaretEdilenler().size();
        labirentPaneli.setAnimasyonIlerlemesi(gosterilenZiyaret, yz.getYol().size());
        oyunBilgisiniGuncelle();
    }

    /** Timer tiki: önce keşif (ziyaret) animasyonu, sonra rota üzerinde yürüme. */
    private void animasyonAdimi() {
        if (!(motor.getOyuncu() instanceof YapayZekaOyuncu)) {
            animasyonuDurdur();
            return;
        }
        YapayZekaOyuncu yz = (YapayZekaOyuncu) motor.getOyuncu();
        int toplamZiyaret = yz.getZiyaretEdilenler().size();

        if (gosterilenZiyaret < toplamZiyaret) {
            // Her tikte tam olarak bir hücre: BFS dalgası, DFS geri dönüşleri, A* odaklanması net görünsün.
            gosterilenZiyaret++;
            labirentPaneli.setAnimasyonIlerlemesi(gosterilenZiyaret, 0);
        } else if (yz.yolBulunduMu() && !motor.oyunBittiMi()) {
            motor.adimAt();
            labirentPaneli.setAnimasyonIlerlemesi(toplamZiyaret, yz.getAdimSayisi() + 1);
        } else {
            labirentPaneli.setAnimasyonIlerlemesi(toplamZiyaret, yz.getYol().size());
            animasyonuDurdur();
        }
        oyunBilgisiniGuncelle();
    }

    private void animasyonuDurdur() {
        if (animasyonZamanlayici != null && animasyonZamanlayici.isRunning()) {
            animasyonZamanlayici.stop();
        }
    }

    // ---------------------------------------------------------------- Klavye

    private void klavyeKontrolleriniBagla() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        tusBagla(im, am, KeyEvent.VK_UP, "yukari", -1, 0);
        tusBagla(im, am, KeyEvent.VK_W, "yukariW", -1, 0);
        tusBagla(im, am, KeyEvent.VK_DOWN, "asagi", 1, 0);
        tusBagla(im, am, KeyEvent.VK_S, "asagiS", 1, 0);
        tusBagla(im, am, KeyEvent.VK_LEFT, "sol", 0, -1);
        tusBagla(im, am, KeyEvent.VK_A, "solA", 0, -1);
        tusBagla(im, am, KeyEvent.VK_RIGHT, "sag", 0, 1);
        tusBagla(im, am, KeyEvent.VK_D, "sagD", 0, 1);

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_H, 0), "ipucu");
        am.put("ipucu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ipucuKullan();
            }
        });
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, 0), "sis");
        am.put("sis", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sisModuDegistir();
            }
        });
    }

    private void tusBagla(InputMap im, ActionMap am, int tusKodu, String ad, int dr, int dc) {
        im.put(KeyStroke.getKeyStroke(tusKodu, 0), ad);
        am.put(ad, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // AI modunda klavye devre dışı
                if (!insanOynayabilirMi()) {
                    return;
                }
                InsanOyuncu insan = (InsanOyuncu) motor.getOyuncu();
                insan.yonAyarla(dr, dc);
                motor.adimAt();

                // Süre ilk başarılı harekette başlar
                if (insanBaslangicMs < 0 && insan.getAdimSayisi() > 0) {
                    insanBaslangicMs = System.currentTimeMillis();
                    sureZamanlayici.start();
                }
                oyunBilgisiniGuncelle();
                labirentPaneli.repaint();

                if (motor.oyunBittiMi()) {
                    insanKazandi();
                }
            }
        });
    }

    // ---------------------------------------------------------------- Dil / metinler

    private void diliDegistir() {
        turkce = !turkce;
        diliGuncelle();
    }

    private void diliGuncelle() {
        setTitle(turkce ? "Labirent Oyunu · ModulPRO" : "Maze Game · ModulPRO");
        int toplamYildiz = ilerleme.toplamYildiz(1, TOPLAM_SEVIYE);
        String yildizMetni = toplamYildiz + " / " + (TOPLAM_SEVIYE * 3);

        // Ana menü
        menuMarkaLabel.setText(turkce ? "Labirent Oyunu" : "Maze Game");
        menuSloganLabel.setText(turkce ? "10 seviye  ·  BFS · DFS · A*  ·  Yıldızları topla"
                                       : "10 levels  ·  BFS · DFS · A*  ·  Collect the stars");
        menuSeviyeRozeti.setRenk(seviyeRengiGetir(mevcutSeviye));
        menuSeviyeRozeti.setIcerik(turkce ? "MEVCUT SEVİYE" : "CURRENT LEVEL",
                seviyeAdiGetir(mevcutSeviye) + "  ·  " + seviyeBoyutuGetir(mevcutSeviye));
        menuYildizRozeti.setIcerik(turkce ? "TOPLAM YILDIZ" : "TOTAL STARS", yildizMetni);
        baslaButon.setText(turkce ? "Başla" : "Start");
        levelSecButon.setText(turkce ? "Level Seç" : "Select Level");
        cikisButon.setText(turkce ? "Çıkış" : "Exit");
        menuDilButon.setText(turkce ? "Dil: TR → EN" : "Lang: EN → TR");

        // Level seçme
        levelBaslikLabel.setText(turkce ? "Seviye Seçin" : "Select Level");
        levelAltBaslikLabel.setText(turkce
                ? "Her boyutta iki seviye: tek = dengeli, çift = yanıltıcı ve daha uzun"
                : "Two levels per size: odd = balanced, even = tricky and longer");
        levelYildizRozeti.setIcerik(turkce ? "TOPLAM YILDIZ" : "TOTAL STARS", yildizMetni);
        for (int i = 0; i < TOPLAM_SEVIYE; i++) {
            int lv = i + 1;
            seviyeKartlari[i].setMetinler(String.valueOf(lv), seviyeAdiGetir(lv),
                    kartAltBasligi(lv), seviyeZorlukGetir(lv));
            seviyeKartlari[i].setIlerleme(ilerleme.enIyiYildiz(lv), ilerleme.tamamlandiMi(lv));
            seviyeKartlari[i].setVurgulu(lv == mevcutSeviye);
        }
        klasikKarti.setMetinler(turkce ? "K" : "C",
                turkce ? "Klasik Harita (Test)" : "Classic Map (Test)",
                kartAltBasligi(KLASIK_SEVIYE), seviyeZorlukGetir(KLASIK_SEVIYE));
        klasikKarti.setIlerleme(ilerleme.enIyiYildiz(KLASIK_SEVIYE), ilerleme.tamamlandiMi(KLASIK_SEVIYE));
        klasikKarti.setVurgulu(mevcutSeviye == KLASIK_SEVIYE);
        levelGeriButon.setText(turkce ? "Ana Menüye Dön" : "Back to Main Menu");

        // Oyun ekranı
        oyunSifirlaButon.setText(turkce ? "Sıfırla" : "Reset");
        yeniHaritaButon.setText(turkce ? "Yeni Harita" : "New Map");
        kiyaslaButon.setText(turkce ? "Kıyasla" : "Compare");
        kiyaslaButon.setToolTipText(turkce ? "BFS, DFS ve A* algoritmalarını bu haritada karşılaştır"
                                           : "Compare BFS, DFS and A* on this map");
        oyunMenuButon.setText(turkce ? "Ana Menü" : "Main Menu");
        oyunDilButon.setText(turkce ? "EN" : "TR");
        hizLabel.setText(turkce ? "HIZ" : "SPEED");
        aiCalistirButon.setText(turkce ? "AI Çalıştır" : "Run AI");
        anlikCozButon.setText(turkce ? "Anlık Çöz" : "Instant");
        modSecici.setMetinler(turkce ? "İnsan" : "Human", "BFS", "DFS", "A*");
        modSecici.setIpuclari(
            turkce ? "İnsan: WASD / Ok tuşları" : "Human: WASD / Arrow keys",
            turkce ? "BFS: Genişlik öncelikli, en kısa yol" : "BFS: Breadth-first, shortest path",
            turkce ? "DFS: Derinlik öncelikli" : "DFS: Depth-first",
            turkce ? "A*: Manhattan sezgiselli, en kısa yol" : "A*: Manhattan heuristic, shortest path");
        modSecici.setSeciliIndeks(seciliModGetir());
        lejantBaslangic.setText(turkce ? "Başlangıç" : "Start");
        lejantCikis.setText(turkce ? "Çıkış" : "Exit");
        lejantKesif.setText(turkce ? "Keşif" : "Explored");
        lejantRota.setText(turkce ? "Rota" : "Route");
        oyunBilgisiniGuncelle();

        // Başarı ekranı
        basariMetinleriniGuncelle();
    }

    private String kartAltBasligi(int seviye) {
        StringBuilder sb = new StringBuilder(seviyeBoyutuGetir(seviye));
        sb.append("  ·  ").append(seviyeProfiliGetir(seviye));
        int enIyi = ilerleme.enIyiAdim(seviye);
        if (enIyi > 0) {
            sb.append("  ·  ").append(turkce ? "En iyi " : "Best ").append(enIyi);
        }
        return sb.toString();
    }

    private void basariMetinleriniGuncelle() {
        if (sonSeviye != TOPLAM_SEVIYE) {
            basariBaslikLabel.setText(turkce ? "Tebrikler!" : "Congratulations!");
            basariDetayLabel.setText(turkce
                    ? seviyeAdiGetir(sonSeviye) + " tamamlandı, çıkışı buldun."
                    : seviyeAdiGetir(sonSeviye) + " completed, you found the exit.");
            devamEtButon.setText((turkce ? "Devam Et  (" : "Continue  (")
                    + seviyeAdiGetir(sonrakiSeviye()) + ")");
        } else {
            basariBaslikLabel.setText(turkce ? "Tüm Seviyeler Bitti!" : "All Levels Completed!");
            basariDetayLabel.setText(turkce
                    ? "Usta seviyesini de başarıyla tamamladın."
                    : "You completed the Master level as well.");
            devamEtButon.setText(turkce ? "Baştan Başla  (Seviye 1)" : "Play Again  (Level 1)");
        }
        if (sonRekor) {
            basariDetayLabel.setText(basariDetayLabel.getText()
                    + (turkce ? "  ·  Yeni rekor!" : "  ·  New record!"));
        }

        int yuzde = sonOptimal > 0 ? (int) Math.round(100.0 * sonAdim / sonOptimal) : 100;
        basariKiyasLabel.setText(turkce
                ? "Senin adımın: " + sonAdim + "   ·   Optimal: " + sonOptimal + "   ·   %" + yuzde
                : "Your steps: " + sonAdim + "   ·   Optimal: " + sonOptimal + "   ·   " + yuzde + "%");
        basariKiyasLabel.setForeground(sonYildiz == 3 ? Tema.YESIL : sonYildiz == 2 ? Tema.ALTIN : Tema.AMBER);

        basariSureBaslik.setText(turkce ? "SÜRE" : "TIME");
        basariSureDeger.setText(Tema.sureBicimle(sonSureMs));
        basariAdimBaslik.setText(turkce ? "ADIM" : "STEPS");
        basariAdimDeger.setText(String.valueOf(sonAdim));
        basariOptimalBaslik.setText(turkce ? "OPTİMAL" : "OPTIMAL");
        basariOptimalDeger.setText(String.valueOf(sonOptimal));
        basariYildizBaslik.setText(turkce ? "YILDIZ" : "STARS");
        basariYildizDeger.setText(sonYildiz + " / 3");
        basariMenuButon.setText(turkce ? "Ana Menü" : "Main Menu");
    }

    private int seciliModGetir() {
        Oyuncu oyuncu = motor.getOyuncu();
        if (oyuncu instanceof BFSOyuncu) {
            return MOD_BFS;
        }
        if (oyuncu instanceof DFSOyuncu) {
            return MOD_DFS;
        }
        if (oyuncu instanceof AStarOyuncu) {
            return MOD_ASTAR;
        }
        return MOD_INSAN;
    }

    private void oyunBilgisiniGuncelle() {
        boolean klasik = mevcutSeviye == KLASIK_SEVIYE;
        oyunBaslikLabel.setText(seviyeAdiGetir(mevcutSeviye) + (klasik ? "" : "  /  " + TOPLAM_SEVIYE));
        oyunAltBaslikLabel.setText(seviyeBoyutuGetir(mevcutSeviye) + "  ·  " + seviyeZorlukGetir(mevcutSeviye)
                + "  ·  " + seviyeProfiliGetir(mevcutSeviye));

        boolean aiModu = motor.yapayZekaModundaMi();
        kontrolDuzeni.show(kontrolKartlari, aiModu ? "AI" : "INSAN");
        // Klasik harita sabittir; yeni rastgele harita yalnızca 1-10. seviyelerde üretilir.
        yeniHaritaButon.setEnabled(!klasik);

        int mod = seciliModGetir();
        String[] modAdlari = turkce ? new String[] {"İnsan", "BFS", "DFS", "A*"}
                                    : new String[] {"Human", "BFS", "DFS", "A*"};
        rozetMod.setRenk(MOD_RENKLERI[mod]);
        rozetMod.setIcerik("MOD", modAdlari[mod]);

        if (!aiModu) {
            insanBilgisiniGuncelle();
            return;
        }

        rozetZiyaret.setVisible(true);
        rozetEk.setVisible(false);
        YapayZekaOyuncu yz = (YapayZekaOyuncu) motor.getOyuncu();
        String yolBaslik = turkce ? "YOL ADIMI" : "PATH STEPS";
        String ziyaretBaslik = turkce ? "ZİYARET EDİLEN" : "VISITED";
        String sureBaslik = turkce ? "SÜRE (MS)" : "TIME (MS)";
        if (!yz.cozulduMu()) {
            rozetAdim.setIcerik(yolBaslik, "—");
            rozetZiyaret.setIcerik(ziyaretBaslik, "—");
            rozetSure.setIcerik(sureBaslik, "—");
        } else {
            String yolBilgi = yz.yolBulunduMu()
                    ? yz.getAdimSayisi() + " / " + yz.getYolAdimSayisi()
                    : (turkce ? "yol yok" : "no path");
            int ziyaret = Math.min(gosterilenZiyaret, yz.getZiyaretEdilenler().size());
            rozetAdim.setIcerik(yolBaslik, yolBilgi);
            rozetZiyaret.setIcerik(ziyaretBaslik, ziyaret + " / " + yz.getZiyaretEdilenler().size());
            rozetSure.setIcerik(sureBaslik, String.format(Locale.US, "%.3f", yz.getCozumSuresiMs()));
        }
        oyunIpucuLabel.setText(turkce
                ? "AI modunda klavye kapalı  ·  Hız animasyon sırasında da değişir"
                : "Keyboard disabled in AI mode  ·  Speed can change mid-animation");
    }

    private void insanBilgisiniGuncelle() {
        int optimal = motor.getLabirent().getEnKisaCozumUzunlugu();
        rozetAdim.setIcerik(turkce ? "ADIM" : "STEPS", String.valueOf(motor.getOyuncu().getAdimSayisi()));
        rozetZiyaret.setVisible(true);
        rozetZiyaret.setIcerik(turkce ? "OPTİMAL" : "OPTIMAL", String.valueOf(optimal));
        sureRozetiniGuncelle();
        rozetEk.setVisible(true);
        rozetEk.setIcerik(turkce ? "İPUCU" : "HINTS", kalanIpucu + " / " + IPUCU_HAKKI);

        ipucuButon.setText((turkce ? "İpucu (H)  · " : "Hint (H)  · ") + kalanIpucu);
        ipucuButon.setEnabled(kalanIpucu > 0 && !motor.oyunBittiMi());
        boolean sis = labirentPaneli.isSisModu();
        sisButon.setSecili(sis);
        sisButon.setText(turkce ? (sis ? "Sis Modu: Açık" : "Sis Modu: Kapalı")
                                : (sis ? "Fog: On" : "Fog: Off"));
        oyunIpucuLabel.setText(turkce
                ? "WASD / Oklar: hareket  ·  H: ipucu  ·  F: sis"
                : "WASD / Arrows: move  ·  H: hint  ·  F: fog");
    }

    // ---------------------------------------------------------------- Yardımcılar

    /** Üst / alt kontrol barları için kart tonlu, ince çizgili şerit. */
    private JPanel seritOlustur(boolean ustBar) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(Tema.KART);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Tema.KENAR);
                int y = ustBar ? getHeight() - 1 : 0;
                g.drawLine(0, y, getWidth(), y);
            }
        };
    }

    private JLabel lejantOlustur(LejantIkonu.Tur tur) {
        JLabel etiket = Tema.etiket("", Font.PLAIN, 12, Tema.YAZI_IKINCIL);
        etiket.setIcon(new LejantIkonu(tur, 16));
        etiket.setIconTextGap(6);
        return etiket;
    }

    private void solaHizala(JLabel etiket) {
        etiket.setHorizontalAlignment(SwingConstants.LEFT);
        etiket.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private ModernButon buyukButon(Color renk, ModernButon.Stil stil, int genislik) {
        ModernButon btn = new ModernButon("", renk, stil);
        btn.setFont(Tema.font(Font.BOLD, 16));
        btn.setYaricap(16);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        Dimension boyut = new Dimension(genislik, 52);
        btn.setPreferredSize(boyut);
        btn.setMaximumSize(boyut);
        return btn;
    }

    private ModernButon kucukButon(Color renk, ModernButon.Stil stil) {
        ModernButon btn = new ModernButon("", renk, stil);
        btn.setFont(Tema.font(Font.BOLD, 13));
        btn.setYaricap(12);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 13, 9, 13));
        return btn;
    }
}

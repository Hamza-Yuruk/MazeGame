import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Her haritaOlustur() çağrısında yepyeni bir rastgele labirent üretir.
 *
 * 1) Growing Tree: aktif hücre listesinden ~%75 en son eklenen hücre (uzun,
 *    kıvrımlı tüneller), ~%25 rastgele bir hücre (sık kavşaklar ve yanıltıcı
 *    çıkmaz sokaklar) seçilerek koridorlar kazılır.
 * 2) Düşük oranlı (%3-5) döngüler yalnızca çıkmaz sokak uçlarında açılır;
 *    böylece kolay kısayollar oluşmaz ama BFS/DFS farkı görünür kalır.
 * 3) Birkaç aday harita üretilip başlangıçtan en uzak hücreye giden en kısa
 *    yolu en uzun olan seçilir (fazla kısa kalan haritalar elenir).
 *
 * İki hazır profil vardır:
 *  - dengeli(): tek numaralı seviyeler; dengeli dallanma, standart çözüm uzunluğu.
 *  - yaniltici(): çift numaralı seviyeler; daha sık kavşak (düşük "en yeni hücre"
 *    olasılığı), daha az döngü (çıkmazlar kapanmaz → daha çok çıkmaz sokak),
 *    çok daha fazla deneme (en uzun rotalı aday seçilir) ve minimum çözüm
 *    uzunluğu eşiği.
 */
public class RastgeleLab extends Sablon {
    private static final double VARSAYILAN_DONGU_ORANI = 0.04;
    private static final double VARSAYILAN_SON_HUCRE_OLASILIGI = 0.75;
    private static final int VARSAYILAN_DENEME_SAYISI = 8;

    private final String ad;
    private final double donguOrani;
    private final double sonHucreOlasiligi;
    private final int denemeSayisi;
    /** Çözüm yolunun açık hücre sayısına oranı için alt sınır (0 = eşik yok). */
    private final double minCozumOrani;

    public RastgeleLab(int satirSayisi, int sutunSayisi, String ad) {
        this(satirSayisi, sutunSayisi, ad, VARSAYILAN_DONGU_ORANI);
    }

    public RastgeleLab(int satirSayisi, int sutunSayisi, String ad, double donguOrani) {
        this(satirSayisi, sutunSayisi, ad, donguOrani, VARSAYILAN_SON_HUCRE_OLASILIGI,
             VARSAYILAN_DENEME_SAYISI, 0.0);
    }

    public RastgeleLab(int satirSayisi, int sutunSayisi, String ad, double donguOrani,
                       double sonHucreOlasiligi, int denemeSayisi, double minCozumOrani) {
        super(tekSayiyaYuvarla(satirSayisi), tekSayiyaYuvarla(sutunSayisi));
        this.ad = ad;
        this.donguOrani = Math.max(0.0, Math.min(1.0, donguOrani));
        this.sonHucreOlasiligi = Math.max(0.0, Math.min(1.0, sonHucreOlasiligi));
        this.denemeSayisi = Math.max(1, denemeSayisi);
        this.minCozumOrani = Math.max(0.0, Math.min(0.9, minCozumOrani));
    }

    /** Tek numaralı seviyeler: dengeli dallanma, standart çözüm uzunluğu (4 deneme, eşik yok). */
    public static RastgeleLab dengeli(int boyut, String ad) {
        return new RastgeleLab(boyut, boyut, ad, 0.05, 0.75, 4, 0.0);
    }

    /**
     * Çift numaralı seviyeler: daha sık kavşak (0.65), çok az döngü (%1 → çıkmazlar
     * açık kalır), 40 adaydan en uzun rotalı harita ve açık hücrelerin en az
     * %50'si kadar çözüm uzunluğu eşiği. Ölçümlerde 15x15 ve üstünde dengeli
     * profile göre ~%20-45 daha uzun çözüm ve ~%15-35 daha fazla çıkmaz sokak verir.
     */
    public static RastgeleLab yaniltici(int boyut, String ad) {
        return new RastgeleLab(boyut, boyut, ad, 0.01, 0.65, 40, 0.50);
    }

    private static int tekSayiyaYuvarla(int deger) {
        int sonuc = Math.max(5, deger);
        return sonuc % 2 == 0 ? sonuc + 1 : sonuc;
    }

    @Override
    public Cell[][] haritaOlustur() {
        Random random = new Random();
        Cell[][] enIyi = null;
        int enUzunCozum = -1;

        // Eşik varsa: en az denemeSayisi kadar dene, eşik aşılmadıysa en fazla 3 katına kadar devam et.
        int esik = 0;
        int ustSinir = denemeSayisi;
        if (minCozumOrani > 0) {
            int koridor = ((satirSayisi - 1) / 2) * ((sutunSayisi - 1) / 2);
            int acikHucre = koridor * 2 - 1;
            esik = (int) Math.round(acikHucre * minCozumOrani);
            ustSinir = denemeSayisi * 3;
        }

        for (int deneme = 0; deneme < ustSinir; deneme++) {
            if (deneme >= denemeSayisi && enUzunCozum >= esik) {
                break;
            }
            Cell[][] aday = tekHaritaUret(random);
            int cozumUzunlugu = Labirent.enUzunCozumUzunlugu(aday);
            if (cozumUzunlugu > enUzunCozum) {
                enUzunCozum = cozumUzunlugu;
                enIyi = aday;
            }
        }
        return enIyi;
    }

    private Cell[][] tekHaritaUret(Random random) {
        Cell[][] harita = new Cell[satirSayisi][sutunSayisi];
        for (int r = 0; r < satirSayisi; r++) {
            for (int c = 0; c < sutunSayisi; c++) {
                harita[r][c] = new Cell(r, c, true);
            }
        }
        koridorlariKaz(harita, random);
        cikmazlardanDonguEkle(harita, random);
        return harita;
    }

    /** Growing Tree algoritması (%75 en yeni, %25 rastgele aktif hücre). */
    private void koridorlariKaz(Cell[][] harita, Random random) {
        List<Cell> aktifler = new ArrayList<>();
        Cell baslangic = harita[1][1];
        baslangic.setWall(false);
        aktifler.add(baslangic);

        int[][] yonler = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};

        while (!aktifler.isEmpty()) {
            int indeks = random.nextDouble() < sonHucreOlasiligi
                    ? aktifler.size() - 1
                    : random.nextInt(aktifler.size());
            Cell mevcut = aktifler.get(indeks);

            List<Cell> adaylar = new ArrayList<>();
            for (int[] y : yonler) {
                int nr = mevcut.getRow() + y[0];
                int nc = mevcut.getCol() + y[1];
                if (icHucreMi(nr, nc) && harita[nr][nc].isWall()) {
                    adaylar.add(harita[nr][nc]);
                }
            }

            if (adaylar.isEmpty()) {
                aktifler.remove(indeks);
                continue;
            }
            Cell secilen = adaylar.get(random.nextInt(adaylar.size()));
            harita[(mevcut.getRow() + secilen.getRow()) / 2]
                  [(mevcut.getCol() + secilen.getCol()) / 2].setWall(false);
            secilen.setWall(false);
            aktifler.add(secilen);
        }
    }

    /**
     * Kalan ince iç duvarların donguOrani kadarı kadar döngü açar; ancak yalnızca
     * çıkmaz sokak uçlarındaki duvarları kırar. Böylece ana koridorlarda kestirme
     * oluşmaz, sadece bazı çıkmazlar başka bir koridora bağlanır.
     */
    private void cikmazlardanDonguEkle(Cell[][] harita, Random random) {
        if (donguOrani <= 0) {
            return;
        }
        // Küçük haritalarda oran 0'a yuvarlanmasın: en az bir döngü olsun ki BFS/DFS farkı oluşabilsin.
        int hedef = Math.max(1, (int) Math.round(inceDuvarSayisi(harita) * donguOrani));

        List<Cell> cikmazlar = new ArrayList<>();
        for (int r = 1; r < satirSayisi - 1; r += 2) {
            for (int c = 1; c < sutunSayisi - 1; c += 2) {
                if (!(r == 1 && c == 1) && acikKomsuSayisi(harita, r, c) == 1) {
                    cikmazlar.add(harita[r][c]);
                }
            }
        }
        Collections.shuffle(cikmazlar, random);

        int[][] yonler = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};
        int kirilan = 0;
        for (Cell cikmaz : cikmazlar) {
            if (kirilan >= hedef) {
                break;
            }
            List<Cell> kirilabilir = new ArrayList<>();
            for (int[] y : yonler) {
                int duvarR = cikmaz.getRow() + y[0];
                int duvarC = cikmaz.getCol() + y[1];
                int karsiR = cikmaz.getRow() + y[0] * 2;
                int karsiC = cikmaz.getCol() + y[1] * 2;
                if (icHucreMi(karsiR, karsiC)
                        && harita[duvarR][duvarC].isWall()
                        && !harita[karsiR][karsiC].isWall()) {
                    kirilabilir.add(harita[duvarR][duvarC]);
                }
            }
            if (!kirilabilir.isEmpty()) {
                kirilabilir.get(random.nextInt(kirilabilir.size())).setWall(false);
                kirilan++;
            }
        }
    }

    /** İki koridor hücresi arasında kalan iç duvar sayısı. */
    private int inceDuvarSayisi(Cell[][] harita) {
        int sayac = 0;
        for (int r = 1; r < satirSayisi - 1; r++) {
            for (int c = 1; c < sutunSayisi - 1; c++) {
                boolean yatay = r % 2 == 1 && c % 2 == 0;
                boolean dikey = r % 2 == 0 && c % 2 == 1;
                if ((yatay || dikey) && harita[r][c].isWall()) {
                    sayac++;
                }
            }
        }
        return sayac;
    }

    private int acikKomsuSayisi(Cell[][] harita, int r, int c) {
        int sayac = 0;
        if (!harita[r - 1][c].isWall()) sayac++;
        if (!harita[r + 1][c].isWall()) sayac++;
        if (!harita[r][c - 1].isWall()) sayac++;
        if (!harita[r][c + 1].isWall()) sayac++;
        return sayac;
    }

    private boolean icHucreMi(int r, int c) {
        return r > 0 && r < satirSayisi - 1 && c > 0 && c < sutunSayisi - 1;
    }

    public double getDonguOrani() {
        return donguOrani;
    }

    public double getSonHucreOlasiligi() {
        return sonHucreOlasiligi;
    }

    public int getDenemeSayisi() {
        return denemeSayisi;
    }

    @Override
    public String getAd() {
        return ad;
    }
}

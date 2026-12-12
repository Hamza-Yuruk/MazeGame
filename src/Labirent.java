import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Labirent {
    private static final int[][] YONLER = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    private final Cell[][] harita;
    private final int satirSayisi;
    private final int sutunSayisi;
    private final Cell baslangic;
    private final Cell cikis;
    private final int enKisaCozumUzunlugu;
    private final String ad;

    public Labirent(Sablon sablon) {
        this.harita = sablon.haritaOlustur();
        this.satirSayisi = harita.length;
        this.sutunSayisi = harita[0].length;
        this.ad = sablon.getAd();
        this.baslangic = harita[1][1];
        this.baslangic.setWall(false);

        // Çıkış: başlangıçtan BFS ile ulaşılabilen en uzak yürünebilir hücre.
        Map<Cell, Integer> mesafeler = bfsMesafeleri(harita, baslangic);
        Cell enUzak = baslangic;
        for (Map.Entry<Cell, Integer> giris : mesafeler.entrySet()) {
            if (giris.getValue() > mesafeler.get(enUzak)) {
                enUzak = giris.getKey();
            }
        }
        this.cikis = enUzak;
        this.enKisaCozumUzunlugu = mesafeler.get(enUzak);
    }

    /** Kaynaktan her yürünebilir hücreye BFS adım mesafesi. */
    public static Map<Cell, Integer> bfsMesafeleri(Cell[][] harita, Cell kaynak) {
        Map<Cell, Integer> mesafe = new HashMap<>();
        Queue<Cell> kuyruk = new ArrayDeque<>();
        mesafe.put(kaynak, 0);
        kuyruk.add(kaynak);

        while (!kuyruk.isEmpty()) {
            Cell mevcut = kuyruk.poll();
            int d = mesafe.get(mevcut);
            for (int[] y : YONLER) {
                int r = mevcut.getRow() + y[0];
                int c = mevcut.getCol() + y[1];
                if (r >= 0 && r < harita.length && c >= 0 && c < harita[0].length
                        && !harita[r][c].isWall() && !mesafe.containsKey(harita[r][c])) {
                    mesafe.put(harita[r][c], d + 1);
                    kuyruk.add(harita[r][c]);
                }
            }
        }
        return mesafe;
    }

    /** (1,1)'den en uzak hücreye olan en kısa yol uzunluğu (harita kalitesi ölçütü). */
    public static int enUzunCozumUzunlugu(Cell[][] harita) {
        int enUzun = 0;
        for (int d : bfsMesafeleri(harita, harita[1][1]).values()) {
            enUzun = Math.max(enUzun, d);
        }
        return enUzun;
    }

    /**
     * BFS ile kaynaktan hedefe en kısa yol (kaynak dahil). İpucu sistemi
     * oyuncunun bulunduğu kareden çıkışa giden yolu bununla hesaplar.
     * Yol yoksa boş liste döner.
     */
    public List<Cell> enKisaYol(Cell kaynak, Cell hedef) {
        Map<Cell, Cell> ebeveyn = new HashMap<>();
        Queue<Cell> kuyruk = new ArrayDeque<>();
        ebeveyn.put(kaynak, null);
        kuyruk.add(kaynak);
        while (!kuyruk.isEmpty()) {
            Cell mevcut = kuyruk.poll();
            if (mevcut.equals(hedef)) {
                break;
            }
            for (Cell komsu : komsulariGetir(mevcut)) {
                if (!ebeveyn.containsKey(komsu)) {
                    ebeveyn.put(komsu, mevcut);
                    kuyruk.add(komsu);
                }
            }
        }
        List<Cell> yol = new ArrayList<>();
        if (!ebeveyn.containsKey(hedef)) {
            return yol;
        }
        for (Cell c = hedef; c != null; c = ebeveyn.get(c)) {
            yol.add(0, c);
        }
        return yol;
    }

    /** Başlangıç hariç, yalnızca tek açık komşusu olan koridor hücresi (çıkmaz sokak) sayısı. */
    public static int cikmazSayisi(Cell[][] harita) {
        int sayac = 0;
        for (int r = 1; r < harita.length - 1; r++) {
            for (int c = 1; c < harita[0].length - 1; c++) {
                if (harita[r][c].isWall() || (r == 1 && c == 1)) {
                    continue;
                }
                int acik = 0;
                if (!harita[r - 1][c].isWall()) acik++;
                if (!harita[r + 1][c].isWall()) acik++;
                if (!harita[r][c - 1].isWall()) acik++;
                if (!harita[r][c + 1].isWall()) acik++;
                if (acik == 1) {
                    sayac++;
                }
            }
        }
        return sayac;
    }

    public boolean yurunebilirMi(int satir, int sutun) {
        return satir >= 0 && satir < satirSayisi
            && sutun >= 0 && sutun < sutunSayisi
            && !harita[satir][sutun].isWall();
    }

    public List<Cell> komsulariGetir(Cell hucre) {
        List<Cell> komsular = new ArrayList<>();
        for (int[] y : YONLER) {
            int yeniSatir = hucre.getRow() + y[0];
            int yeniSutun = hucre.getCol() + y[1];
            if (yurunebilirMi(yeniSatir, yeniSutun)) {
                komsular.add(harita[yeniSatir][yeniSutun]);
            }
        }
        return komsular;
    }

    public Cell[][] getHarita() {
        return harita;
    }

    public int getSatirSayisi() {
        return satirSayisi;
    }

    public int getSutunSayisi() {
        return sutunSayisi;
    }

    public Cell getHucre(int satir, int sutun) {
        return harita[satir][sutun];
    }

    public Cell getBaslangic() {
        return baslangic;
    }

    public Cell getCikis() {
        return cikis;
    }

    /** Başlangıçtan çıkışa en kısa yolun adım sayısı. */
    public int getEnKisaCozumUzunlugu() {
        return enKisaCozumUzunlugu;
    }

    public String getAd() {
        return ad;
    }
}

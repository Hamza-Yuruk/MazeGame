import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A* (A-Star) araması: f(n) = g(n) + h(n).
 * g: başlangıçtan gerçek adım maliyeti, h: hedefe Manhattan mesafesi
 * (|r1 - r2| + |c1 - c2|). Manhattan mesafesi 4 yönlü hareketlerde tutarlı
 * (consistent) olduğu için A* her zaman en kısa yolu bulur; ancak BFS'ye göre
 * hedef yönündeki hücreleri öncelediği için genellikle daha az hücre ziyaret eder.
 */
public class AStarOyuncu extends YapayZekaOyuncu {

    /** Öncelik kuyruğu kaydı: hücre + g + f + eklenme sırası (eşitlikte FIFO). */
    private static final class Dugum {
        final Cell hucre;
        final int g;
        final int f;
        final int h;
        final long sira;

        Dugum(Cell hucre, int g, int h, long sira) {
            this.hucre = hucre;
            this.g = g;
            this.h = h;
            this.f = g + h;
            this.sira = sira;
        }
    }

    public AStarOyuncu(Cell baslangic) {
        super("A*", baslangic);
    }

    /** Manhattan mesafesi sezgisel fonksiyonu. */
    public static int manhattan(Cell a, Cell b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
    }

    @Override
    protected void coz(Labirent labirent) {
        Cell baslangic = labirent.getBaslangic();
        Cell hedef = labirent.getCikis();

        // Önce en küçük f; eşitse hedefe daha yakın (küçük h); o da eşitse önce eklenen.
        PriorityQueue<Dugum> acikListe = new PriorityQueue<>((a, b) -> {
            if (a.f != b.f) {
                return Integer.compare(a.f, b.f);
            }
            if (a.h != b.h) {
                return Integer.compare(a.h, b.h);
            }
            return Long.compare(a.sira, b.sira);
        });
        Map<Cell, Integer> gSkoru = new HashMap<>();
        Map<Cell, Cell> parentMap = new HashMap<>();
        Set<Cell> kapaliListe = new HashSet<>();
        long sayac = 0;

        gSkoru.put(baslangic, 0);
        acikListe.add(new Dugum(baslangic, 0, manhattan(baslangic, hedef), sayac++));

        while (!acikListe.isEmpty()) {
            Dugum dugum = acikListe.poll();
            Cell mevcut = dugum.hucre;
            // Daha iyi bir g ile zaten işlenmiş eski kayıtları atla (lazy deletion).
            if (!kapaliListe.add(mevcut)) {
                continue;
            }
            ziyaretEdilenler.add(mevcut);

            if (mevcut.equals(hedef)) {
                yol.addAll(yolCikar(parentMap, baslangic, hedef));
                return;
            }

            for (Cell komsu : labirent.komsulariGetir(mevcut)) {
                if (kapaliListe.contains(komsu)) {
                    continue;
                }
                int yeniG = dugum.g + 1;
                Integer eskiG = gSkoru.get(komsu);
                if (eskiG == null || yeniG < eskiG) {
                    gSkoru.put(komsu, yeniG);
                    parentMap.put(komsu, mevcut);
                    acikListe.add(new Dugum(komsu, yeniG, manhattan(komsu, hedef), sayac++));
                }
            }
        }
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Yapay zekâ oyuncularının ortak tabanı. Alt sınıflar yalnızca coz(Labirent)
 * metodunu uygular; ziyaret sırası, çözüm yolu, süre ölçümü ve yol üzerinde
 * adım adım ilerleme burada ortaktır.
 */
public abstract class YapayZekaOyuncu extends Oyuncu {
    protected final List<Cell> ziyaretEdilenler = new ArrayList<>();
    protected final List<Cell> yol = new ArrayList<>();
    protected long cozumSuresiNs;

    private int yolIndeksi;
    private boolean cozuldu;

    public YapayZekaOyuncu(String ad, Cell baslangic) {
        super(ad, baslangic);
    }

    /** Labirenti çözer, süreyi ölçer ve oyuncuyu başlangıca hazırlar. */
    public void hazirla(Labirent labirent) {
        ziyaretEdilenler.clear();
        yol.clear();
        mevcutHucre = labirent.getBaslangic();
        adimSayisi = 0;
        yolIndeksi = 0;

        long basla = System.nanoTime();
        coz(labirent);
        cozumSuresiNs = System.nanoTime() - basla;
        cozuldu = true;
    }

    /** Alt sınıf: ziyaretEdilenler ve yol listelerini doldurur. */
    protected abstract void coz(Labirent labirent);

    /** parentMap üzerinden hedeften başlangıca geri giderek yolu çıkarır. */
    protected List<Cell> yolCikar(Map<Cell, Cell> parentMap, Cell baslangic, Cell hedef) {
        LinkedList<Cell> sonuc = new LinkedList<>();
        if (!hedef.equals(baslangic) && !parentMap.containsKey(hedef)) {
            return sonuc;
        }
        Cell adim = hedef;
        while (adim != null) {
            sonuc.addFirst(adim);
            if (adim.equals(baslangic)) {
                break;
            }
            adim = parentMap.get(adim);
        }
        return sonuc;
    }

    @Override
    public Cell sonrakiHamle(Labirent labirent) {
        if (!cozuldu) {
            hazirla(labirent);
        }
        if (yolIndeksi < yol.size() - 1) {
            yolIndeksi++;
            mevcutHucre = yol.get(yolIndeksi);
            adimSayisi++;
        }
        return mevcutHucre;
    }

    @Override
    public void sifirla(Cell baslangic) {
        super.sifirla(baslangic);
        ziyaretEdilenler.clear();
        yol.clear();
        cozumSuresiNs = 0;
        yolIndeksi = 0;
        cozuldu = false;
    }

    public boolean cozulduMu() {
        return cozuldu;
    }

    public boolean yolBulunduMu() {
        return !yol.isEmpty();
    }

    public List<Cell> getZiyaretEdilenler() {
        return Collections.unmodifiableList(ziyaretEdilenler);
    }

    public List<Cell> getYol() {
        return Collections.unmodifiableList(yol);
    }

    /** Başlangıç hücresi hariç yol uzunluğu (adım sayısı). */
    public int getYolAdimSayisi() {
        return Math.max(0, yol.size() - 1);
    }

    public long getCozumSuresiNs() {
        return cozumSuresiNs;
    }

    public double getCozumSuresiMs() {
        return cozumSuresiNs / 1_000_000.0;
    }
}

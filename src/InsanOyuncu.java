import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class InsanOyuncu extends Oyuncu {
    private int dSatir = 0;
    private int dSutun = 0;
    /** Oyuncunun yürüdüğü kareler (iz / breadcrumb ve sis modunun hafızası). */
    private final Set<Cell> izler = new LinkedHashSet<>();

    public InsanOyuncu(Cell baslangic) {
        super("Oyuncu", baslangic);
        izler.add(baslangic);
    }

    public void yonAyarla(int dSatir, int dSutun) {
        this.dSatir = dSatir;
        this.dSutun = dSutun;
    }

    @Override
    public Cell sonrakiHamle(Labirent labirent) {
        int yeniSatir = mevcutHucre.getRow() + dSatir;
        int yeniSutun = mevcutHucre.getCol() + dSutun;

        if ((dSatir != 0 || dSutun != 0) && labirent.yurunebilirMi(yeniSatir, yeniSutun)) {
            mevcutHucre = labirent.getHucre(yeniSatir, yeniSutun);
            adimSayisi++;
            izler.add(mevcutHucre);
        }

        dSatir = 0;
        dSutun = 0;
        return mevcutHucre;
    }

    @Override
    public void sifirla(Cell baslangic) {
        super.sifirla(baslangic);
        izler.clear();
        izler.add(baslangic);
        dSatir = 0;
        dSutun = 0;
    }

    public Set<Cell> getIzler() {
        return Collections.unmodifiableSet(izler);
    }
}

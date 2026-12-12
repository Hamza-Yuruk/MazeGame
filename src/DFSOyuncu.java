import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Derinlik öncelikli arama: bir yolu sonuna kadar dener, en kısa yolu garanti etmez. */
public class DFSOyuncu extends YapayZekaOyuncu {

    public DFSOyuncu(Cell baslangic) {
        super("DFS", baslangic);
    }

    @Override
    protected void coz(Labirent labirent) {
        Cell baslangic = labirent.getBaslangic();
        Cell hedef = labirent.getCikis();

        Deque<Cell> yigin = new ArrayDeque<>();
        Set<Cell> ziyaretSet = new HashSet<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        yigin.push(baslangic);

        while (!yigin.isEmpty()) {
            Cell mevcut = yigin.pop();
            if (!ziyaretSet.add(mevcut)) {
                continue;
            }
            ziyaretEdilenler.add(mevcut);

            if (mevcut.equals(hedef)) {
                yol.addAll(yolCikar(parentMap, baslangic, hedef));
                return;
            }

            // Ters sırayla eklenir ki ilk komşu (yukarı) ilk keşfedilsin.
            List<Cell> komsular = labirent.komsulariGetir(mevcut);
            for (int i = komsular.size() - 1; i >= 0; i--) {
                Cell komsu = komsular.get(i);
                if (!ziyaretSet.contains(komsu)) {
                    parentMap.put(komsu, mevcut);
                    yigin.push(komsu);
                }
            }
        }
    }
}

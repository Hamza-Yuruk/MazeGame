import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Genişlik öncelikli arama: her zaman en kısa yolu bulur. */
public class BFSOyuncu extends YapayZekaOyuncu {

    public BFSOyuncu(Cell baslangic) {
        super("BFS", baslangic);
    }

    @Override
    protected void coz(Labirent labirent) {
        Cell baslangic = labirent.getBaslangic();
        Cell hedef = labirent.getCikis();

        Queue<Cell> kuyruk = new ArrayDeque<>();
        Set<Cell> ziyaretSet = new HashSet<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        kuyruk.add(baslangic);
        ziyaretSet.add(baslangic);

        while (!kuyruk.isEmpty()) {
            Cell mevcut = kuyruk.poll();
            ziyaretEdilenler.add(mevcut);

            if (mevcut.equals(hedef)) {
                yol.addAll(yolCikar(parentMap, baslangic, hedef));
                return;
            }

            for (Cell komsu : labirent.komsulariGetir(mevcut)) {
                if (ziyaretSet.add(komsu)) {
                    parentMap.put(komsu, mevcut);
                    kuyruk.add(komsu);
                }
            }
        }
    }
}

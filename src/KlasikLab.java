public class KlasikLab extends Sablon {

    public KlasikLab() {
        super(11, 11);
    }

    @Override
    public Cell[][] haritaOlustur() {
        int[][] taslak = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1},
            {1, 0, 1, 1, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 0, 1, 0, 1, 0, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 1},
            {1, 1, 1, 0, 1, 1, 1, 0, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };

        Cell[][] harita = new Cell[satirSayisi][sutunSayisi];
        for (int r = 0; r < satirSayisi; r++) {
            for (int c = 0; c < sutunSayisi; c++) {
                harita[r][c] = new Cell(r, c, taslak[r][c] == 1);
            }
        }
        return harita;
    }

    @Override
    public String getAd() {
        return "Klasik Labirent";
    }
}
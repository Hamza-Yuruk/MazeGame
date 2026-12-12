public class OyunMotoru {
    private Labirent labirent;
    private Oyuncu oyuncu;
    private boolean oyunBitti;

    public OyunMotoru(Sablon sablon) {
        labirentYukle(sablon);
    }

    /** Yeni harita yükler; seçili oyuncu türü (İnsan/BFS/DFS) korunur. */
    public void labirentYukle(Sablon sablon) {
        this.labirent = new Labirent(sablon);
        if (oyuncu == null) {
            oyuncu = new InsanOyuncu(labirent.getBaslangic());
        } else {
            oyuncu.sifirla(labirent.getBaslangic());
        }
        this.oyunBitti = false;
    }

    /** Aynı harita üzerinde oyuncu türünü değiştirir (polimorfik). */
    public void oyuncuSec(Oyuncu yeniOyuncu) {
        yeniOyuncu.sifirla(labirent.getBaslangic());
        this.oyuncu = yeniOyuncu;
        this.oyunBitti = false;
    }

    /** Seçili oyuncu bir yapay zekâ ise labirenti çözdürür ve onu döndürür; değilse null. */
    public YapayZekaOyuncu yapayZekayiHazirla() {
        if (!(oyuncu instanceof YapayZekaOyuncu)) {
            return null;
        }
        YapayZekaOyuncu yz = (YapayZekaOyuncu) oyuncu;
        oyunBitti = false;
        yz.hazirla(labirent);
        return yz;
    }

    public boolean adimAt() {
        if (oyunBitti) {
            return false;
        }
        oyuncu.sonrakiHamle(labirent);
        if (oyuncu.getMevcutHucre().equals(labirent.getCikis())) {
            oyunBitti = true;
        }
        return true;
    }

    public void sifirla() {
        oyuncu.sifirla(labirent.getBaslangic());
        oyunBitti = false;
    }

    public boolean yapayZekaModundaMi() {
        return oyuncu instanceof YapayZekaOyuncu;
    }

    public Labirent getLabirent() {
        return labirent;
    }

    public Oyuncu getOyuncu() {
        return oyuncu;
    }

    public boolean oyunBittiMi() {
        return oyunBitti;
    }
}

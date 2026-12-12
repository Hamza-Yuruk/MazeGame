public abstract class Oyuncu {
    protected String ad;
    protected Cell mevcutHucre;
    protected int adimSayisi;

    public Oyuncu(String ad, Cell baslangic) {
        this.ad = ad;
        this.mevcutHucre = baslangic;
        this.adimSayisi = 0;
    }

    public abstract Cell sonrakiHamle(Labirent labirent);

    public void sifirla(Cell baslangic) {
        this.mevcutHucre = baslangic;
        this.adimSayisi = 0;
    }

    public String getAd() {
        return ad;
    }

    public Cell getMevcutHucre() {
        return mevcutHucre;
    }

    public int getAdimSayisi() {
        return adimSayisi;
    }
}
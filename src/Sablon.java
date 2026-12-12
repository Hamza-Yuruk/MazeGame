public abstract class Sablon {
    protected int satirSayisi;
    protected int sutunSayisi;

    public Sablon(int satirSayisi, int sutunSayisi) {
        this.satirSayisi = satirSayisi;
        this.sutunSayisi = sutunSayisi;
    }

    public int getSatirSayisi() {
        return satirSayisi;
    }

    public int getSutunSayisi() {
        return sutunSayisi;
    }

    public abstract Cell[][] haritaOlustur();

    public abstract String getAd();
}
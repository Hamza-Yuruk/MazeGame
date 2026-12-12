import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Tamamlanan seviyeleri, en iyi yıldızları ve en iyi adım sayılarını proje
 * kökündeki ilerleme.properties dosyasında saklar. Dosya yoksa veya bozuksa
 * hatasız şekilde sıfırdan başlar.
 */
public class IlerlemeKaydi {
    public static final String DOSYA_ADI = "ilerleme.properties";

    private final Path dosya;
    private final Properties veri = new Properties();

    public IlerlemeKaydi() {
        this(Paths.get(System.getProperty("user.dir"), DOSYA_ADI));
    }

    public IlerlemeKaydi(Path dosya) {
        this.dosya = dosya;
        yukle();
    }

    // ------------------------------------------------------------ Derecelendirme

    /** Optimal yolun ≤1.15 katı → 3, ≤1.40 katı → 2, diğer → 1 yıldız. */
    public static int yildizHesapla(int adim, int optimal) {
        if (optimal <= 0) {
            return 3;
        }
        double oran = (double) adim / optimal;
        if (oran <= 1.15) {
            return 3;
        }
        if (oran <= 1.40) {
            return 2;
        }
        return 1;
    }

    // ------------------------------------------------------------ Okuma

    public boolean tamamlandiMi(int seviye) {
        return Boolean.parseBoolean(veri.getProperty(anahtar(seviye, "tamamlandi"), "false"));
    }

    public int enIyiYildiz(int seviye) {
        return tamSayi(anahtar(seviye, "yildiz"), 0);
    }

    /** Hiç tamamlanmadıysa 0. */
    public int enIyiAdim(int seviye) {
        return tamSayi(anahtar(seviye, "enIyiAdim"), 0);
    }

    public int toplamYildiz(int ilkSeviye, int sonSeviye) {
        int toplam = 0;
        for (int s = ilkSeviye; s <= sonSeviye; s++) {
            toplam += enIyiYildiz(s);
        }
        return toplam;
    }

    public int mevcutSeviye(int varsayilan) {
        return tamSayi("mevcutSeviye", varsayilan);
    }

    // ------------------------------------------------------------ Yazma

    /**
     * Seviye sonucunu kaydeder ve dosyaya yazar.
     * @return yeni bir rekor (daha fazla yıldız veya daha az adım) kırıldıysa true
     */
    public boolean sonucKaydet(int seviye, int yildiz, int adim) {
        boolean rekor = false;
        if (!tamamlandiMi(seviye)) {
            rekor = true;
        }
        veri.setProperty(anahtar(seviye, "tamamlandi"), "true");
        if (yildiz > enIyiYildiz(seviye)) {
            veri.setProperty(anahtar(seviye, "yildiz"), String.valueOf(yildiz));
            rekor = true;
        }
        int eskiAdim = enIyiAdim(seviye);
        if (eskiAdim == 0 || adim < eskiAdim) {
            veri.setProperty(anahtar(seviye, "enIyiAdim"), String.valueOf(adim));
            rekor = true;
        }
        kaydet();
        return rekor;
    }

    public void mevcutSeviyeKaydet(int seviye) {
        veri.setProperty("mevcutSeviye", String.valueOf(seviye));
        kaydet();
    }

    // ------------------------------------------------------------ Dosya

    private void yukle() {
        if (!Files.isRegularFile(dosya)) {
            return;
        }
        try (InputStream giris = Files.newInputStream(dosya)) {
            veri.load(giris);
        } catch (IOException | IllegalArgumentException e) {
            veri.clear(); // Bozuk dosya: sıfırdan başla.
        }
    }

    private void kaydet() {
        try (OutputStream cikis = Files.newOutputStream(dosya)) {
            veri.store(cikis, "Labirent Oyunu - ModulPRO ilerleme kaydi");
        } catch (IOException e) {
            // Yazılamazsa oyun yine de çalışmaya devam eder.
            System.err.println("Ilerleme kaydedilemedi: " + e.getMessage());
        }
    }

    private int tamSayi(String anahtar, int varsayilan) {
        try {
            return Integer.parseInt(veri.getProperty(anahtar, String.valueOf(varsayilan)).trim());
        } catch (NumberFormatException e) {
            return varsayilan;
        }
    }

    private static String anahtar(int seviye, String alan) {
        return "seviye." + seviye + "." + alan;
    }
}

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Tek tıkla geçilebilen, seçili parçası vurgulu "segmented control". */
public class ModSecici extends JPanel {
    private final ModernButon[] segmentler;
    private IntConsumer dinleyici;
    private int seciliIndeks;

    public ModSecici(Color... renkler) {
        super(new FlowLayout(FlowLayout.LEFT, 4, 4));
        setOpaque(false);
        segmentler = new ModernButon[renkler.length];
        for (int i = 0; i < renkler.length; i++) {
            final int indeks = i;
            ModernButon segment = new ModernButon("", renkler[i], ModernButon.Stil.SEGMENT);
            segment.setFont(Tema.font(Font.BOLD, 12));
            segment.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
            segment.setYaricap(10);
            segment.addActionListener(e -> {
                if (indeks != seciliIndeks) {
                    setSeciliIndeks(indeks);
                    if (dinleyici != null) {
                        dinleyici.accept(indeks);
                    }
                }
            });
            segmentler[i] = segment;
            add(segment);
        }
        setSeciliIndeks(0);
    }

    public void setMetinler(String... metinler) {
        for (int i = 0; i < segmentler.length && i < metinler.length; i++) {
            segmentler[i].setText(metinler[i]);
        }
        revalidate();
        repaint();
    }

    public void setIpuclari(String... ipuclari) {
        for (int i = 0; i < segmentler.length && i < ipuclari.length; i++) {
            segmentler[i].setToolTipText(ipuclari[i]);
        }
    }

    /** Daha küçük yazı ve dar iç boşluk (ör. hız seçici). */
    public void kompaktYap() {
        for (ModernButon segment : segmentler) {
            segment.setFont(Tema.font(Font.BOLD, 11));
            segment.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            segment.setYaricap(9);
        }
        ((FlowLayout) getLayout()).setHgap(3);
        ((FlowLayout) getLayout()).setVgap(3);
        revalidate();
    }

    /** Dinleyiciyi tetiklemeden seçimi değiştirir. */
    public void setSeciliIndeks(int indeks) {
        seciliIndeks = indeks;
        for (int i = 0; i < segmentler.length; i++) {
            segmentler[i].setSecili(i == indeks);
        }
    }

    public int getSeciliIndeks() {
        return seciliIndeks;
    }

    public void setDinleyici(IntConsumer dinleyici) {
        this.dinleyici = dinleyici;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Tema.kaliteliCizim(g2);
        g2.setColor(Tema.ARKA);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.setColor(Tema.KENAR);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        g2.dispose();
    }
}
